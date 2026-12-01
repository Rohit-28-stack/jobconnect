package com.jobconnect.service;

import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ResourceNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ResumeStorageService {
    private  final Set<String>allowedExtention=Set.of("pdf", "doc", "docx");
    @Value("${app.upload.dir:uploads/resumes}")
    private String uploadDirectory;

    public  String storeResume(MultipartFile file){
        if(file==null || file.isEmpty()){
            throw new BadRequestException("Please select a resume file");
        }
        if(file.getSize()>5*1024*1024){
            throw new BadRequestException(
                    "Resume file size cannot exceed 5 MB");
        }
        String originalFilename=file.getOriginalFilename();

        if(originalFilename==null || !StringUtils.hasText(originalFilename)){
            throw new BadRequestException("Invalid file name");
        }
        String extension = StringUtils
                .getFilenameExtension(originalFilename);
        if (extension == null ||
                !allowedExtention.contains(
                        extension.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException(
                    "Only PDF, DOC and DOCX files are allowed");
        }
        String storedFilename =
                UUID.randomUUID() + "." +
                        extension.toLowerCase(Locale.ROOT);

        try {
            Path uploadPath = Paths.get(uploadDirectory)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            Path destination = uploadPath
                    .resolve(storedFilename)
                    .normalize();

            if (!destination.startsWith(uploadPath)) {
                throw new BadRequestException("Invalid file path");
            }
            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return storedFilename;
            }
        catch (IOException ex) {
            throw new IllegalStateException(
                    "Could not store resume file", ex);
        }

    }

    public Resource loadresume(String filename){
        if(filename==null || filename.isBlank()){
            throw new ResourceNotFoundException("Resume not found");
        }
        try {
            Path uploadPath = Paths.get(uploadDirectory)
                    .toAbsolutePath()
                    .normalize();
            Path filePath = uploadPath.resolve(filename)
                    .normalize();
            if (!filePath.startsWith(uploadPath)) {
                throw new BadRequestException("Invalid file path");
            }
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new ResourceNotFoundException("Resume file not found");
        }
        catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Resume file not found");
        }
    }

    public  void  deleteresume(String filename){
        if(filename==null || filename.isBlank()){
            return;
        }
        try {
            Path uploadPath=Paths.get(uploadDirectory)
                    .toAbsolutePath()
                    .normalize();
            Path filpath=uploadPath.resolve(filename)
                    .normalize();
            if(!filpath.startsWith(uploadPath)){
                throw new BadRequestException("Invalid file path");
            }
            Files.deleteIfExists(filpath);
        }catch (IOException ex){
            throw new IllegalStateException("Could not delete old resume", ex);
        }
    }
}
