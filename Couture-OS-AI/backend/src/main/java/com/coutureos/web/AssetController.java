package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.DesignAsset;
import com.coutureos.service.AssetStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetStorageService storageService;

    public AssetController(AssetStorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping
    public List<DesignAsset> list(@RequestParam(required = false) Long garmentId,
                                  @RequestParam(required = false) Long collectionId) {
        return storageService.list(garmentId, collectionId);
    }

    @GetMapping("/{id}")
    public DesignAsset get(@PathVariable Long id) {
        return storageService.get(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER','MANUFACTURER')")
    public DesignAsset upload(@RequestPart("file") MultipartFile file,
                              @RequestParam(required = false) String name,
                              @RequestParam(defaultValue = "IMAGE") String assetType,
                              @RequestParam(required = false) Long garmentId,
                              @RequestParam(required = false) Long collectionId,
                              @RequestParam(defaultValue = "false") boolean aiGenerated) {
        DesignAsset.AssetType type;
        try {
            type = DesignAsset.AssetType.valueOf(assetType.trim().toUpperCase());
        } catch (Exception ex) {
            throw ApiException.badRequest("Invalid assetType. Allowed: IMAGE, GLB, TEXTURE, REFERENCE, TECH_PACK, DOCUMENT");
        }
        return storageService.store(file, name, type, garmentId, collectionId, aiGenerated);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        DesignAsset asset = storageService.get(id);
        Resource resource = storageService.load(id);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        try {
            if (asset.getContentType() != null) {
                mediaType = MediaType.parseMediaType(asset.getContentType());
            }
        } catch (Exception ignored) {
            // fall back to octet-stream
        }
        String filename = asset.getName() == null ? "asset-" + id : asset.getName();
        if (filename.contains(".") == false) {
            filename = filename + extensionOf(asset.getStorageKey());
        }
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public void delete(@PathVariable Long id) {
        storageService.delete(id);
    }

    private String extensionOf(String key) {
        int dot = key.lastIndexOf('.');
        return dot >= 0 ? key.substring(dot) : "";
    }
}
