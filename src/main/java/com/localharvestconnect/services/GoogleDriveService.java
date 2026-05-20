package com.localharvestconnect.services;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.Permission;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author S DYWILI
 */
/**
 * GoogleDriveService — Uploads produce images to Google Drive and returns a
 * publicly accessible URL. The URL is then stored in Supabase
 * (produce.photo_url).
 *
 * Requires: google.drive.folder-id — target folder ID in Drive
 * google.drive.credentials-path — path to service account JSON key file
 */
@Service
public class GoogleDriveService {

    @Value("${google.drive.folder-id}")
    private String folderId;

    @Value("${google.drive.credentials-path}")
    private String credentialsPath;

    private static final String APPLICATION_NAME = "LocalHarvestConnect";

    /**
     * Uploads a MultipartFile image to Google Drive.
     *
     * @param photo the image file from the farmer's form
     * @return a direct public URL of the form:
     * https://drive.google.com/uc?export=view&id=FILE_ID
     * @throws java.io.IOException
     */
    public String uploadImage(MultipartFile photo) throws IOException {
        Drive driveService = buildDriveService();

        // Set file metadata
        File fileMetadata = new File();
        fileMetadata.setName(photo.getOriginalFilename());
        fileMetadata.setParents(List.of(folderId));

        // Upload the file content
        InputStreamContent mediaContent = new InputStreamContent(
                photo.getContentType(),
                photo.getInputStream()
        );

        File uploadedFile = driveService.files().create(fileMetadata, mediaContent)
                .setFields("id")
                .execute();

        String fileId = uploadedFile.getId();

        // Make the file publicly readable
        Permission publicPermission = new Permission()
                .setType("anyone")
                .setRole("reader");
        driveService.permissions().create(fileId, publicPermission).execute();

        // Return the direct view URL (works as an <img src="...">)
        return "https://drive.google.com/uc?export=view&id=" + fileId;
    }

    private Drive buildDriveService() throws IOException {
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream(credentialsPath))
                .createScoped(Collections.singleton(DriveScopes.DRIVE_FILE));

        try {
            return new Drive.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    JacksonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials)
            ).setApplicationName(APPLICATION_NAME).build();
        } catch (Exception e) {
            throw new IOException("Failed to initialise Google Drive client: " + e.getMessage(), e);
        }
    }
}
