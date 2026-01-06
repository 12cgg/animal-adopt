package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.AdoptionRequestMapper;
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.AdoptionRequest;
import org.example.animaladopt.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AdoptionRequestMapper adoptionRequestMapper;

    /**
     * 获取用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        try {
            User user = userMapper.findById(id);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }
            // 不返回密码
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取用户信息失败", "error", e.getMessage()));
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            User user = userMapper.findById(id);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }

            // 更新允许的字段
            if (updates.get("email") != null) {
                user.setEmail((String) updates.get("email"));
            }
            if (updates.get("phone") != null) {
                user.setPhone((String) updates.get("phone"));
            }
            if (updates.get("address") != null) {
                user.setAddress((String) updates.get("address"));
            }
            if (updates.get("occupation") != null) {
                user.setOccupation((String) updates.get("occupation"));
            }
            if (updates.get("experience") != null) {
                user.setExperience((String) updates.get("experience"));
            }

            int result = userMapper.update(user);
            if (result > 0) {
                user.setPassword(null);
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.status(500).body(Map.of("message", "更新用户信息失败"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "更新用户信息失败", "error", e.getMessage()));
        }
    }

    /**
     * 获取用户的领养申请记录
     */
    @GetMapping("/{userId}/adoption-requests")
    public ResponseEntity<?> getUserAdoptionRequests(
            @PathVariable Long userId,
            @RequestParam(value = "status", required = false) String status) {
        try {
            List<AdoptionRequest> requests = adoptionRequestMapper.findByUserIdAndStatus(userId, status);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取领养申请记录失败", "error", e.getMessage()));
        }
    }
    
    /**
     * 上传用户头像
     */
    @PostMapping(value = "/{id}/avatar", consumes = {"multipart/form-data"})
    public ResponseEntity<?> uploadAvatar(@PathVariable Long id, @RequestParam("avatar") org.springframework.web.multipart.MultipartFile avatarFile) {
        try {
            // 检查文件是否为空
            if (avatarFile.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "文件不能为空"));
            }
            
            // 检查文件类型
            String contentType = avatarFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("message", "请选择图片文件"));
            }
            
            // 检查文件大小
            if (avatarFile.getSize() > 100 * 1024 * 1024) { // 100MB
                return ResponseEntity.badRequest().body(Map.of("message", "图片大小不能超过100MB"));
            }
            
            // 生成唯一文件名
            String originalFilename = avatarFile.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = "avatar-" + id + "-" + System.currentTimeMillis() + extension;
            
            // 保存到uploads/avatars目录
            java.nio.file.Path uploadDir = java.nio.file.Paths.get("uploads", "avatars").toAbsolutePath();
            if (!java.nio.file.Files.exists(uploadDir)) {
                java.nio.file.Files.createDirectories(uploadDir);
            }
            java.nio.file.Path targetPath = uploadDir.resolve(filename);
            java.nio.file.Files.copy(avatarFile.getInputStream(), targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            
            // 更新用户头像路径
            String avatarUrl = "/uploads/avatars/" + filename;
            User user = userMapper.findById(id);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }
            user.setProfilePic(avatarUrl);
            userMapper.update(user);
            
            return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "上传头像失败", "error", e.getMessage()));
        }
    }

    /**
     * 新增：返回用户头像地址的便捷接口。优先使用用户表中的 profile_pic，
     * 如果为空则在 uploads/avatars 目录中查找与用户 ID 相关的上传文件，并返回第一个匹配的 URL。
     */
    @GetMapping("/{id}/avatar-url")
    public Map<String, Object> getUserAvatarUrl(@PathVariable Long id) {
        try {
            // 1. 首先检查数据库中的 profile_pic
            User user = userMapper.findById(id);
            if (user != null && user.getProfilePic() != null && !user.getProfilePic().isBlank()) {
                return Map.of("avatarUrl", user.getProfilePic());
            }

            // 2. 在 uploads/avatars 目录中查找与此用户相关的文件
            Path avatarsDir = Paths.get("uploads", "avatars").toAbsolutePath();
            if (Files.exists(avatarsDir) && Files.isDirectory(avatarsDir)) {
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(avatarsDir)) {
                    for (Path p : ds) {
                        String name = p.getFileName().toString();
                        // 上传时的命名规则为 avatar-<id>-<timestamp>.<ext>
                        if (name.contains("-" + id + "-") || name.startsWith(id + ".") || name.startsWith("avatar-" + id + "-")) {
                            return Map.of("avatarUrl", "/uploads/avatars/" + name);
                        }
                    }
                } catch (Exception ignored) {
                }

                // 还可以尝试常见的直接命名 <id>.<ext>
                String[] exts = new String[]{".png", ".jpg", ".jpeg", ".webp", ".gif"};
                for (String ext : exts) {
                    Path p = avatarsDir.resolve(id + ext);
                    if (Files.exists(p)) {
                        return Map.of("avatarUrl", "/uploads/avatars/" + p.getFileName().toString());
                    }
                }
            }

            // 3. 未找到，返回 null（前端可用默认图）
            return Map.of("avatarUrl", null);
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("avatarUrl", null, "error", e.getMessage());
        }
    }
}