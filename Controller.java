package com.challenge.mediaHandlerApi.solution;

import com.challenge.mediaHandlerApi.nochange.JwtUtils;
import com.challenge.mediaHandlerApi.nochange.ImageFile;
import com.challenge.mediaHandlerApi.nochange.UserInfo;
import com.challenge.mediaHandlerApi.nochange.AuthRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@RestController
public class Controller {

    private static final byte[] ERROR_BYTES = "Error Occured".getBytes(StandardCharsets.UTF_8);

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private UserInfoRepository userRepo;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
            
            if (authentication.isAuthenticated()) {
                String token = jwtUtils.generateToken(authRequest.getUsername());
                return ResponseEntity.ok(token);
            } else {
                return ResponseEntity.status(400).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(400).build();
        }
    }

    @PostMapping("/media/upload")
    public ResponseEntity<ImageFileResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            
            String filePath = uploadDir + "/" + file.getOriginalFilename();
            file.transferTo(new File(filePath));
            
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            Optional<UserInfo> userOpt = userRepo.findByName(username);
            
            if (!userOpt.isPresent()) {
                return ResponseEntity.status(401).build();
            }
            
            UserInfo user = userOpt.get();
            
            ImageFile imageFile = new ImageFile();
            imageFile.setFilename(file.getOriginalFilename());
            imageFile.setContentType(file.getContentType());
            imageFile.setPath(filePath);
            imageFile.setUser(user);
            
            ImageFile savedImage = imageRepository.save(imageFile);
            
            ImageFileResponse response = new ImageFileResponse(
                savedImage.getId(),
                savedImage.getFilename(),
                savedImage.getContentType(),
                savedImage.getPath(),
                savedImage.getUser().getId()
            );
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/media/download/{id}")
    public byte[] downloadImage(@PathVariable("id") Integer id) {
        try {
            Optional<ImageFile> imageFileOpt = imageRepository.findById(id);
            
            if (!imageFileOpt.isPresent()) {
                return ERROR_BYTES;
            }
            
            ImageFile imageFile = imageFileOpt.get();
            
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            Optional<UserInfo> userOpt = userRepo.findByName(username);
            
            if (!userOpt.isPresent()) {
                return ERROR_BYTES;
            }
            
            UserInfo currentUser = userOpt.get();
            
            // Check if current user owns this file
            if (imageFile.getUser().getId() != currentUser.getId()) {
                return ERROR_BYTES;
            }
            
            // Read and return file content
            return Files.readAllBytes(Paths.get(imageFile.getPath()));
            
        } catch (Exception e) {
            return ERROR_BYTES;
        }
    }
}
