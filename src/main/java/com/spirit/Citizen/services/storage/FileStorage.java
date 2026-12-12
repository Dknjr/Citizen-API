package com.spirit.Citizen.services.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Stockage des pièces jointes (photos des signalements, justificatifs des demandes).
 * Deux implémentations : Google Cloud Storage si des identifiants sont fournis,
 * sinon le disque local, pour pouvoir lancer l'API sans compte cloud.
 */
public interface FileStorage {

    /** Enregistre le fichier et renvoie l'URL à laquelle il pourra être consulté. */
    String store(MultipartFile file) throws IOException;
}
