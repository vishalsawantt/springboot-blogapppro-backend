package com.blogapp.utility;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

import com.amazonaws.services.s3.model.ObjectMetadata;
import com.blogapp.constants.ErrorConstants;
import com.blogapp.exception.BlogAppException;
import com.cloudinary.Cloudinary;

import net.coobird.thumbnailator.Thumbnails;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.apache.commons.codec.binary.Base64;


@Component
public class CloudinaryFileUtility {
	
 	private static final Logger logger = LogManager.getLogger(CloudinaryFileUtility.class);

    private final Cloudinary cloudinary;

    public CloudinaryFileUtility(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }


     //Upload compressed image (used for listing, feed, thumbnail)
     
//    public Map<String, String> uploadCompressedBase64(String base64, String folder) {
//        try {
//            Map<String, Object> options = new HashMap<>();
//            options.put("folder", folder + "/compressed");
//            options.put("quality", "auto:low");   // compression
//            options.put("fetch_format", "auto");
//            options.put("resource_type", "image");
//
//            Map<?, ?> result = cloudinary.uploader().upload(base64, options);
//
//            return Map.of(
//                "url", result.get("secure_url").toString(),
//                "publicId", result.get("public_id").toString()
//            );
//        } catch (Exception e) {
//            throw new RuntimeException("Compressed image upload failed", e);
//        }
//    }
    public String uploadCompressedEncodedFiletoCloudinary(String base64, String originalFileName) {

        try {
            int commaIndex = base64.indexOf(",");
            byte[] content = Base64.decodeBase64(base64.substring(commaIndex + 1));

            // Compress image manually 
            ByteArrayInputStream inputStream = new ByteArrayInputStream(content);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            Thumbnails.of(inputStream)
                    .scale(1.0f)
                    .outputQuality(0.3f)
                    .outputFormat("jpg")
                    .toOutputStream(outputStream);

            byte[] compressedBytes = outputStream.toByteArray();

            // Upload compressed bytes to Cloudinary
            Map<String, Object> options = new HashMap<>();
            options.put("folder", "blog/posts/compressed");
            options.put("resource_type", "image");

            Map<?, ?> result = cloudinary.uploader()
                    .upload(compressedBytes, options);

            // Return Cloudinary details
//            return Map.of(
//                    "url", result.get("secure_url").toString(),
//                    "publicId", result.get("public_id").toString()
//            );
            return result.get("secure_url").toString(); 


        } catch (Exception e) {
            throw new RuntimeException("Compressed image upload failed", e);
        }
    }

    
     //Upload original image (used for zoom / download)
     
//    public Map<String, String> uploadOriginalBase64(String base64, String folder) {
//        try {
//            Map<String, Object> options = new HashMap<>();
//            options.put("folder", folder + "/original");
//            options.put("quality", "auto:best"); // original quality
//            options.put("fetch_format", "auto");
//            options.put("resource_type", "image");
//
//            Map<?, ?> result = cloudinary.uploader().upload(base64, options);
//
//            return Map.of(
//                "url", result.get("secure_url").toString(),
//                "publicId", result.get("public_id").toString()
//            );
//        } catch (Exception e) {
//            throw new RuntimeException("Original image upload failed", e);
//        }
//    }
    
//    public String uploadOriginalEncodedFileToCloudinary(
//            String base64,
//            String folder
//    ) {
//        try {
//            Map<String, Object> options = new HashMap<>();
//            options.put("folder", folder + "/original");
//            options.put("resource_type", "image");
//
//            // VERY IMPORTANT:
//            // auto:best = original / max quality
//            options.put("quality", "auto:best");
//            options.put("fetch_format", "auto");
//
//            Map<?, ?> result = cloudinary.uploader().upload(base64, options);
//
////            return Map.of(
////                    "url", result.get("secure_url").toString(),
////                    "publicId", result.get("public_id").toString()
////            );
//            return result.get("secure_url").toString(); 
//
//
//        } catch (Exception e) {
//            throw new RuntimeException("Original image upload failed", e);
//        }
//    }
    
    public String uploadOriginalEncodedFileToCloudinary(
            String base64,
            String originalFileName
    ) {
        try {
            int commaIndex = base64.indexOf(",");
            byte[] content = Base64.decodeBase64(base64.substring(commaIndex + 1));

            Map<String, Object> options = new HashMap<>();
            options.put("folder", "blog/posts/original");
            options.put("resource_type", "image");
            options.put("quality", "auto:best");
            options.put("fetch_format", "auto");

            Map<?, ?> result = cloudinary.uploader().upload(content, options);

            return result.get("secure_url").toString();

        } catch (Exception e) {
            throw new RuntimeException("Original image upload failed", e);
        }
    }



    /**
     * Delete image using publicId
     */
    public void deleteFile(String publicId){
        try {
            cloudinary.uploader().destroy(publicId, Map.of());
        } catch (Exception e) {
            throw new RuntimeException("Image delete failed", e);
        }
    }
}
