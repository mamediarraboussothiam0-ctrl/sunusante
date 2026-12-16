package sn.sunusante.notification;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import sn.sunusante.config.Configuration;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API « SMS Sénégal » d'Orange Developer : jeton OAuth2 (client_credentials) gardé en mémoire jusqu'à son
 * expiration, puis {@code POST /smsmessaging/v1/outbound/{expéditeur}/requests}.
 * Identifiants : {@code sms.orange.client_id}, {@code sms.orange.client_secret} (fichier application.local.properties
 * ou variables d'environnement SUNU_SMS_ORANGE_*, jamais dans le code), {@code sms.orange.expediteur} (+221…).
 */
public final class OrangeSmsSender implements CanalSms {

    private static final String API = "https://api.orange.com";

    private final String autorisation;
    private final String expediteur;
    private final String nomExpediteur;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper json = new ObjectMapper();
    private String jeton;
    private Instant expireLe = Instant.EPOCH;

    public OrangeSmsSender(Configuration config) {
        String id = config.obligatoire("sms.orange.client_id");
        String secret = config.obligatoire("sms.orange.client_secret");
        this.autorisation = "Basic " + Base64.getEncoder().encodeToString((id + ":" + secret).getBytes(StandardCharsets.UTF_8));
        this.expediteur = "tel:" + config.obligatoire("sms.orange.expediteur");
        this.nomExpediteur = config.texte("sms.orange.nom_expediteur", null);
    }

    @Override
    public void envoyer(String numero, String texte) throws CanalEmail.EchecEnvoiException {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("address", "tel:" + numero);
        message.put("senderAddress", expediteur);
        if (nomExpediteur != null) {
            message.put("senderName", nomExpediteur);
        }
        message.put("outboundSMSTextMessage", Map.of("message", CanalSms.gsm7(texte)));
        HttpResponse<String> r;
        try {
            r = http.send(HttpRequest.newBuilder(URI.create(API + "/smsmessaging/v1/outbound/"
                                    + URLEncoder.encode(expediteur, StandardCharsets.UTF_8) + "/requests"))
                            .timeout(Duration.ofSeconds(20))
                            .header("Authorization", "Bearer " + jeton())
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(
                                    Map.of("outboundSMSMessageRequest", message))))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new CanalEmail.EchecEnvoiException("Orange SMS injoignable : " + e.getMessage(), e, false);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CanalEmail.EchecEnvoiException("Envoi interrompu", e, false);
        }
        int s = r.statusCode();
        if (s == 201 || s == 200) {
            return;
        }
        if (s == 401) {
            oublierJeton();
        }
        // 400 (numéro invalide…), 403 (forfait épuisé, pays non autorisé) : réessayer ne sert à rien
        boolean definitif = s == 400 || s == 403 || s == 404;
        throw new CanalEmail.EchecEnvoiException("Orange SMS a répondu " + s, null, definitif);
    }

    private synchronized String jeton() throws IOException, InterruptedException, CanalEmail.EchecEnvoiException {
        if (jeton != null && Instant.now().isBefore(expireLe)) {
            return jeton;
        }
        HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create(API + "/oauth/v3/token"))
                        .timeout(Duration.ofSeconds(20))
                        .header("Authorization", autorisation)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() != 200) {
            throw new CanalEmail.EchecEnvoiException("Jeton Orange refusé (" + r.statusCode() + ") : vérifiez "
                    + "sms.orange.client_id et sms.orange.client_secret", null, r.statusCode() == 401);
        }
        JsonNode n = json.readTree(r.body());
        jeton = n.path("access_token").asText();
        // Marge d'une minute avant l'expiration annoncée
        expireLe = Instant.now().plusSeconds(Math.max(60, n.path("expires_in").asLong(3600) - 60));
        return jeton;
    }

    private synchronized void oublierJeton() {
        jeton = null;
    }
}
