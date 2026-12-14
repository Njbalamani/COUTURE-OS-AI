package com.coutureos.service;

import com.coutureos.common.ApiException;
import com.coutureos.config.AppProperties;
import com.coutureos.domain.DesignAsset;
import com.coutureos.repository.DesignAssetRepository;
import com.coutureos.repository.GarmentRepository;
import com.coutureos.repository.CollectionRepository;
import com.coutureos.security.TenantContext;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class AssetStorageService {

    private static final Set<String> IMAGE_EXT = Set.of("png", "jpg", "jpeg", "webp", "gif");
    private static final Set<String> MODEL_EXT = Set.of("glb", "gltf");
    private static final Set<String> DOC_EXT = Set.of("pdf", "csv", "json", "txt", "zip");

    private final DesignAssetRepository assetRepository;
    private final GarmentRepository garmentRepository;
    private final CollectionRepository collectionRepository;
    private final AppProperties properties;
    private final Path root;

    public AssetStorageService(DesignAssetRepository assetRepository, GarmentRepository garmentRepository,
                               CollectionRepository collectionRepository, AppProperties properties) {
        this.assetRepository = assetRepository;
        this.garmentRepository = garmentRepository;
        this.collectionRepository = collectionRepository;
        this.properties = properties;
        this.root = Paths.get(properties.getUploads().getDir()).toAbsolutePath().normalize();
    }

    @PostConstruct
    void init() throws IOException {
        Files.createDirectories(root);
    }

    @Transactional
    public DesignAsset store(MultipartFile file, String name, DesignAsset.AssetType type,
                             Long garmentId, Long collectionId, boolean aiGenerated) {
        Long tenantId = TenantContext.require();
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("A file is required");
        }
        String original = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename();
        String extension = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        validateExtension(type, extension);
        long limitMb = (type == DesignAsset.AssetType.GLB) ? properties.getUploads().getMaxModelMb()
                : properties.getUploads().getMaxImageMb();
        if (file.getSize() > limitMb * 1024 * 1024) {
            throw ApiException.badRequest("File exceeds the " + limitMb + "MB limit for " + type);
        }
        if (garmentId != null) {
            garmentRepository.findByIdAndTenantId(garmentId, tenantId)
                    .orElseThrow(() -> ApiException.badRequest("Garment not found for this tenant"));
        }
        if (collectionId != null) {
            collectionRepository.findByIdAndTenantId(collectionId, tenantId)
                    .orElseThrow(() -> ApiException.badRequest("Collection not found for this tenant"));
        }

        String safeName = original.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safeName.length() > 80) {
            safeName = safeName.substring(safeName.length() - 80);
        }
        String storageKey = tenantId + "/" + UUID.randomUUID() + "-" + safeName;
        Path target = root.resolve(storageKey).normalize();
        if (!target.startsWith(root)) {
            throw ApiException.badRequest("Invalid storage path");
        }
        String checksum;
        try {
            Files.createDirectories(target.getParent());
            try (InputStream in = file.getInputStream()) {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                DigestInputStream dis = new DigestInputStream(in, digest);
                Files.copy(dis, target, StandardCopyOption.REPLACE_EXISTING);
                checksum = HexFormat.of().formatHex(digest.digest());
            }
        } catch (Exception ex) {
            throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store asset");
        }

        DesignAsset asset = new DesignAsset();
        asset.setTenantId(tenantId);
        asset.setName(name != null && !name.isBlank() ? name.trim() : original);
        asset.setAssetType(type);
        asset.setStorageKey(storageKey);
        asset.setContentType(file.getContentType());
        asset.setSizeBytes(file.getSize());
        asset.setChecksum(checksum);
        asset.setAiGenerated(aiGenerated);
        asset.setUploadedBy(TenantContext.email().orElse("system"));
        asset.setGarment(garmentId == null ? null : garmentRepository.findByIdAndTenantId(garmentId, tenantId).orElse(null));
        asset.setCollection(collectionId == null ? null : collectionRepository.findByIdAndTenantId(collectionId, tenantId).orElse(null));
        assetRepository.save(asset);
        asset.setUrl("/api/assets/" + asset.getId() + "/download");
        assetRepository.save(asset);
        return asset;
    }

    private void validateExtension(DesignAsset.AssetType type, String extension) {
        boolean ok = switch (type) {
            case IMAGE, TEXTURE, REFERENCE -> IMAGE_EXT.contains(extension);
            case GLB -> MODEL_EXT.contains(extension);
            case TECH_PACK, DOCUMENT -> DOC_EXT.contains(extension);
        };
        if (!ok) {
            throw ApiException.badRequest("Unsupported file extension '." + extension + "' for asset type " + type);
        }
    }

    @Transactional(readOnly = true)
    public List<DesignAsset> list(Long garmentId, Long collectionId) {
        Long tenantId = TenantContext.require();
        if (garmentId != null) {
            return assetRepository.findAllByTenantIdAndGarmentId(tenantId, garmentId);
        }
        if (collectionId != null) {
            return assetRepository.findAllByTenantIdAndCollectionId(tenantId, collectionId);
        }
        return assetRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public Resource load(Long id) {
        DesignAsset asset = assetRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Asset not found"));
        Path path = root.resolve(asset.getStorageKey()).normalize();
        if (!path.startsWith(root) || !Files.exists(path)) {
            throw ApiException.notFound("Asset file is missing");
        }
        return new FileSystemResource(path);
    }

    @Transactional(readOnly = true)
    public DesignAsset get(Long id) {
        return assetRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Asset not found"));
    }

    @Transactional
    public void delete(Long id) {
        DesignAsset asset = get(id);
        try {
            Files.deleteIfExists(root.resolve(asset.getStorageKey()).normalize());
        } catch (IOException ignored) {
            // file cleanup best-effort; metadata removal still proceeds
        }
        assetRepository.delete(asset);
    }
}
