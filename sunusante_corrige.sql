/*==============================================================*/
/* Nom de SGBD :  MySQL                                         */
/* Base : SUNUSANTE - script genere par PowerAMC puis corrige   */
/*==============================================================*/

create database if not exists SUNUSANTE_MPD character set utf8mb4 collate utf8mb4_general_ci;

use SUNUSANTE_MPD;

/* Desactive les controles de cles etrangeres pendant les drop  */
set foreign_key_checks = 0;

drop table if exists AGENT_ACCUEIL;

drop table if exists CONSULTATION;

drop table if exists CRENEAU;

drop table if exists DOSSIER_PATIENT;

drop table if exists MEDECIN;

drop table if exists NOTIFICATION;

drop table if exists PATIENT;

drop table if exists PRESCRIPTION;

drop table if exists RENDEZ_VOUS;

drop table if exists SERVICE;

drop table if exists SPECIALITE;

drop table if exists UTILISATEUR;

set foreign_key_checks = 1;

/*==============================================================*/
/* Table : UTILISATEUR (entite mere de l'heritage)              */
/*==============================================================*/
create table UTILISATEUR
(
   ID_UTILISATEUR       int not null auto_increment,
   NOM                  varchar(100),
   PRENOM               varchar(100),
   EMAIL                varchar(255),
   TELEPHONE            varchar(30),
   MOT_DE_PASSE         varchar(255),
   STATUT               varchar(30),
   DATE_CREATION        datetime,
   primary key (ID_UTILISATEUR),
   unique (EMAIL)
);

/*==============================================================*/
/* Table : AGENT_ACCUEIL (herite de UTILISATEUR)                */
/*==============================================================*/
create table AGENT_ACCUEIL
(
   ID_UTILISATEUR       int not null,
   primary key (ID_UTILISATEUR)
);

/*==============================================================*/
/* Table : SERVICE                                              */
/*==============================================================*/
create table SERVICE
(
   ID_SERVICE           int not null auto_increment,
   NOM                  varchar(100),
   LOCALISATION         varchar(255),
   TELEPHONE            varchar(30),
   primary key (ID_SERVICE)
);

/*==============================================================*/
/* Table : SPECIALITE                                           */
/*==============================================================*/
create table SPECIALITE
(
   ID_SPECIALITE        int not null auto_increment,
   LIBELLE              varchar(100),
   DESCRIPTION          text,
   SENSIBLE             bool,
   ACTIVE               bool,
   primary key (ID_SPECIALITE)
);

/*==============================================================*/
/* Table : MEDECIN (herite de UTILISATEUR)                      */
/*==============================================================*/
create table MEDECIN
(
   ID_UTILISATEUR       int not null,
   ID_SERVICE           int not null,
   ID_SPECIALITE        int not null,
   TITRE                varchar(40),
   NUMERO_ORDRE         varchar(50),
   DUREE_CONSULTATION   int,
   primary key (ID_UTILISATEUR)
);

/*==============================================================*/
/* Table : PATIENT                                              */
/*==============================================================*/
create table PATIENT
(
   ID_PATIENT           int not null auto_increment,
   NOM                  varchar(100),
   PRENOM               varchar(100),
   DATE_NAISSANCE       date,
   SEXE                 varchar(40),
   TELEPHONE            varchar(30),
   EMAIL                varchar(255),
   PREFERENCE_CONTACT   varchar(80),
   ADRESSE              varchar(255),
   COMMUNE              varchar(100),
   primary key (ID_PATIENT)
);

/*==============================================================*/
/* Table : DOSSIER_PATIENT                                      */
/*==============================================================*/
create table DOSSIER_PATIENT
(
   ID_DOSSIER           int not null auto_increment,
   ID_UTILISATEUR       int not null,
   ID_PATIENT           int not null,
   NUMERO_DOSSIER       varchar(80),
   STATUT               varchar(30),
   DATE_CREATION        datetime,
   primary key (ID_DOSSIER),
   unique (ID_PATIENT)
);

/*==============================================================*/
/* Table : CRENEAU                                              */
/*==============================================================*/
create table CRENEAU
(
   ID_CRENEAU           int not null auto_increment,
   ID_UTILISATEUR       int not null,
   DEBUT                datetime,
   FIN                  datetime,
   STATUT               varchar(30),
   primary key (ID_CRENEAU)
);

/*==============================================================*/
/* Table : CONSULTATION                                         */
/*==============================================================*/
create table CONSULTATION
(
   ID_CONSULTATION      int not null auto_increment,
   ID_RDV               int not null,
   DEBUT                datetime,
   FIN                  datetime,
   MOTIF                text,
   DIAGNOSTIC           text,
   TRAITEMENT           text,
   RECOMMANDATIONS      text,
   SUIVI_NECESSAIRE     bool,
   STATUT               varchar(30),
   primary key (ID_CONSULTATION),
   unique (ID_RDV)
);

/*==============================================================*/
/* Table : RENDEZ_VOUS                                          */
/*==============================================================*/
create table RENDEZ_VOUS
(
   ID_RDV               int not null auto_increment,
   ID_CONSULTATION      int,
   ID_CRENEAU           int not null,
   ID_DOSSIER           int not null,
   ID_UTILISATEUR       int not null,
   REFERENCE            varchar(80),
   TYPE                 varchar(50),
   STATUT               varchar(30),
   DATE_CREATION        datetime,
   primary key (ID_RDV)
);

/*==============================================================*/
/* Table : PRESCRIPTION                                         */
/*==============================================================*/
create table PRESCRIPTION
(
   ID_PRESCRIPTION      int not null auto_increment,
   ID_CONSULTATION      int not null,
   MEDICAMENT           varchar(100),
   POSOLOGIE            varchar(90),
   DUREE                varchar(50),
   primary key (ID_PRESCRIPTION)
);

/*==============================================================*/
/* Table : NOTIFICATION                                         */
/*==============================================================*/
create table NOTIFICATION
(
   ID_NOTIFICATION      int not null auto_increment,
   ID_RDV               int not null,
   CANAL                varchar(60),
   TYPE                 varchar(50),
   SUJET                varchar(50),
   STATUT               varchar(30),
   DATE_ENVOI           datetime,
   primary key (ID_NOTIFICATION)
);

/*==============================================================*/
/* Cles etrangeres                                              */
/*==============================================================*/
alter table AGENT_ACCUEIL add constraint FK_HERITAGE_3 foreign key (ID_UTILISATEUR)
      references UTILISATEUR (ID_UTILISATEUR) on delete restrict on update restrict;

alter table CONSULTATION add constraint FK_DONNER_LIEU foreign key (ID_RDV)
      references RENDEZ_VOUS (ID_RDV) on delete restrict on update restrict;

alter table CRENEAU add constraint FK_PROPOSER foreign key (ID_UTILISATEUR)
      references MEDECIN (ID_UTILISATEUR) on delete restrict on update restrict;

alter table DOSSIER_PATIENT add constraint FK_OUVRIR foreign key (ID_UTILISATEUR)
      references AGENT_ACCUEIL (ID_UTILISATEUR) on delete restrict on update restrict;

alter table DOSSIER_PATIENT add constraint FK_POSSEDER foreign key (ID_PATIENT)
      references PATIENT (ID_PATIENT) on delete restrict on update restrict;

alter table MEDECIN add constraint FK_EXERCER foreign key (ID_SPECIALITE)
      references SPECIALITE (ID_SPECIALITE) on delete restrict on update restrict;

alter table MEDECIN add constraint FK_HERITAGE_2 foreign key (ID_UTILISATEUR)
      references UTILISATEUR (ID_UTILISATEUR) on delete restrict on update restrict;

alter table MEDECIN add constraint FK_RATTACHER foreign key (ID_SERVICE)
      references SERVICE (ID_SERVICE) on delete restrict on update restrict;

alter table NOTIFICATION add constraint FK_PREVENIR foreign key (ID_RDV)
      references RENDEZ_VOUS (ID_RDV) on delete restrict on update restrict;

alter table PRESCRIPTION add constraint FK_PRESCRIRE foreign key (ID_CONSULTATION)
      references CONSULTATION (ID_CONSULTATION) on delete restrict on update restrict;

alter table RENDEZ_VOUS add constraint FK_CONCERNER foreign key (ID_DOSSIER)
      references DOSSIER_PATIENT (ID_DOSSIER) on delete restrict on update restrict;

alter table RENDEZ_VOUS add constraint FK_ENREGISTRER foreign key (ID_UTILISATEUR)
      references AGENT_ACCUEIL (ID_UTILISATEUR) on delete restrict on update restrict;

alter table RENDEZ_VOUS add constraint FK_OCCUPER foreign key (ID_CRENEAU)
      references CRENEAU (ID_CRENEAU) on delete restrict on update restrict;

alter table RENDEZ_VOUS add constraint FK_PROGRAMMER_SUIVI foreign key (ID_CONSULTATION)
      references CONSULTATION (ID_CONSULTATION) on delete restrict on update restrict;
