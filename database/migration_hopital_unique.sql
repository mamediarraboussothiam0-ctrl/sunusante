-- SunuSanté — l'application concerne un seul établissement : l'Hôpital Saint Jean de Dieu de Thiès.
-- Les services de l'ancien second établissement (Ophtalmologie, Médecine interne) lui sont rattachés.
USE sunusante;
UPDATE service SET etablissement_id = (SELECT id FROM etablissement WHERE code = 'HSJD')
 WHERE etablissement_id <> (SELECT id FROM etablissement WHERE code = 'HSJD');
DELETE FROM etablissement WHERE code <> 'HSJD';
