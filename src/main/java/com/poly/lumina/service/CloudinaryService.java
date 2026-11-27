package com.poly.lumina.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    /** Tải file lên Cloudinary vào thư mục {@code folderName} và trả về URL https của file. */
    public String uploadFileAndGetUrl(MultipartFile file, String folderName) throws IOException {
        Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", folderName));
        return result.get("secure_url").toString();
    }
}
