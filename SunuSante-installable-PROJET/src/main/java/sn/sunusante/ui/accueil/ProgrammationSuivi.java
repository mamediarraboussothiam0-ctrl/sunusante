package sn.sunusante.ui.accueil;

import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.repository.RendezVousRepository.SuiviAProgrammer;
import sn.sunusante.service.PatientService;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

import java.util.function.Consumer;

/**
 * Programmer un suivi demandé par un médecin : la prise de rendez-vous s'ouvre directement chez CE médecin
 * (partagé par les pages « Suivis à programmer » et « Fiche patient »).
 */
final class ProgrammationSuivi {

    private ProgrammationSuivi() {
    }

    static void ouvrir(SuiviAProgrammer s, PatientService patients, NavigationAccueil navigation, Taches taches,
                       Consumer<String> erreur) {
        MedecinOffre medecin = new MedecinOffre(s.medecinId(), s.medecin(), s.specialite(), null, s.lieu(), null);
        taches.executer(() -> patients.fiche(s.patientId()),
                fiche -> navigation.prendreRendezVous(fiche, null, medecin),
                e -> erreur.accept(MessagesErreur.message(e)));
    }
}
