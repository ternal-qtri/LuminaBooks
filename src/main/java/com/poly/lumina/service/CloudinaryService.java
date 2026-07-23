package com.poly.lumina.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /**
     * Tải file lên Cloudinary
     *
     * @param file       File cần tải lên (MultipartFile)
     * @param folderName Tên thư mục trên Cloudinary (có thể để null nếu không cần)
     * @return Map chứa các thông tin của file sau khi upload (url, public_id, ...)
     * @throws IOException Nếu có lỗi trong quá trình đọc file
     */
    public Map uploadFile(MultipartFile file, String folderName) throws IOException {
        Map params = ObjectUtils.asMap(
                "folder", folderName != null ? folderName : "lumina"
        );
        return cloudinary.uploader().upload(file.getBytes(), params);
    }

    /**
     * Tải file lên Cloudinary và chỉ trả về URL
     *
     * @param file       File cần tải lên (MultipartFile)
     * @param folderName Tên thư mục trên Cloudinary
     * @return Chuỗi URL của file đã tải lên
     * @throws IOException Nếu có lỗi trong quá trình đọc file
     */
    public String uploadFileAndGetUrl(MultipartFile file, String folderName) throws IOException {
        Map uploadResult = uploadFile(file, folderName);
        return uploadResult.get("secure_url").toString();
    }

    /**
     * Xóa file trên Cloudinary
     *
     * @param publicId ID công khai của file trên Cloudinary
     * @return Map chứa kết quả xóa
     * @throws IOException Nếu có lỗi trong quá trình kết nối tới Cloudinary
     */
    public Map deleteFile(String publicId) throws IOException {
        return cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}
