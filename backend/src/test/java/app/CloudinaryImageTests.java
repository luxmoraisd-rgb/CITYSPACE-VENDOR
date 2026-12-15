package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.cloudinary.utils.ObjectUtils;

import app.dao.ActivityImageDao;
import app.dao.StorePhotoDAO;
import app.dto.ActivityImageRequest;
import app.dto.ActivityImageResponse;
import app.entity.StorePhoto;
import app.service.CloudinaryImageDeleteService;
import app.service.StoreUserSyncService;
import app.service.impl.ActivityImageServiceImpl;
import app.service.impl.CloudinaryImageDeleteServiceImpl;
import app.service.impl.StorePhotoServiceImpl;
import app.util.CloudinaryImageUtil;
import app.util.CloudinaryImageUtil.CloudinaryAsset;
import app.util.FileStorageUtil;

class CloudinaryImageTests {

    private static final String TINY_PNG_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=";
    private static final byte[] TINY_PNG_BYTES = Base64.getDecoder().decode(TINY_PNG_BASE64);

    private Cloudinary configuredCloudinarySpy() {
        return spy(new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "demo-cloud",
                "api_key", "demo-key",
                "api_secret", "demo-secret",
                "secure", true
        )));
    }

    @Test
    void parseAssetHandlesCdnPrivateAndSignedDownloadUrls() {
        CloudinaryAsset cdnAsset = CloudinaryImageUtil.parseAsset(
                "https://res.cloudinary.com/demo-cloud/image/private/v1700000000/cityspace/store/VND1/photo-1.png");
        assertNotNull(cdnAsset);
        assertEquals("demo-cloud", cdnAsset.cloudName());
        assertEquals("private", cdnAsset.deliveryType());
        assertEquals("cityspace/store/VND1/photo-1", cdnAsset.publicId());
        assertEquals("png", cdnAsset.format());

        CloudinaryAsset downloadAsset = CloudinaryImageUtil.parseAsset(
                "https://api.cloudinary.com/v1_1/demo-cloud/image/download?public_id=cityspace%2Fstore%2FVND1%2Fphoto-1&type=private&format=png&expires_at=1893456000&api_key=k&signature=sig");
        assertNotNull(downloadAsset);
        assertEquals("demo-cloud", downloadAsset.cloudName());
        assertEquals("private", downloadAsset.deliveryType());
        assertEquals("cityspace/store/VND1/photo-1", downloadAsset.publicId());
        assertEquals("png", downloadAsset.format());

        assertNull(CloudinaryImageUtil.parseAsset("http://localhost:8081/uploads/test.png"));
    }

    @Test
    void toSignedUrlGeneratesSignedPrivateDownloadAndRestoresCanonicalUrl() {
        Cloudinary realCloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "demo-cloud",
                "api_key", "demo-key",
                "api_secret", "demo-secret",
                "secure", true
        ));
        CloudinaryImageUtil util = new CloudinaryImageUtil(realCloudinary, "private", 1800L);

        String canonical = "https://res.cloudinary.com/demo-cloud/image/private/v1700000000/cityspace/dining/VND1/logo/abc.jpg";
        String signed = util.toSignedUrl(canonical);

        assertTrue(signed.startsWith("https://api.cloudinary.com/v1_1/demo-cloud/image/download?"));
        assertTrue(signed.contains("signature="));
        assertTrue(signed.contains("expires_at="));
        assertTrue(signed.contains("type=private"));
        assertTrue(signed.contains("public_id=cityspace%2Fdining%2FVND1%2Flogo%2Fabc"));

        assertEquals(
                "https://res.cloudinary.com/demo-cloud/image/private/cityspace/dining/VND1/logo/abc.jpg",
                util.toStorageUrl(signed)
        );
        assertEquals("data:image/png;base64," + TINY_PNG_BASE64, util.toSignedUrl("data:image/png;base64," + TINY_PNG_BASE64));

        String publicUrl = "https://res.cloudinary.com/demo-cloud/image/upload/v1/sample.jpg";
        assertEquals(publicUrl, util.toSignedUrl(publicUrl));

        Cloudinary unconfigured = new Cloudinary(ObjectUtils.asMap("cloud_name", "", "api_key", "", "api_secret", ""));
        CloudinaryImageUtil unconfiguredUtil = new CloudinaryImageUtil(unconfigured, "private", 1800L);
        assertEquals(canonical, unconfiguredUtil.toSignedUrl(canonical));
    }

    @Test
    @SuppressWarnings("unchecked")
    void uploadIfDataUrlAndStoreFilesUsePrivateTypeAndCleanupOnFailure() throws Exception {
        Cloudinary cloudinary = configuredCloudinarySpy();
        Uploader uploader = mock(Uploader.class);
        doReturn(uploader).when(cloudinary).uploader();

        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of(
                        "secure_url", "https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/store/VND1/pic1.png",
                        "public_id", "cityspace/store/VND1/pic1"))
                .thenThrow(new RuntimeException("Simulated upload failure"));
        when(uploader.destroy(eq("cityspace/store/VND1/pic1"), anyMap()))
                .thenReturn(Map.of("result", "ok"));

        CloudinaryImageUtil util = new CloudinaryImageUtil(cloudinary, "private", 3600L);

        String storedUrl = util.uploadIfDataUrl("data:image/png;base64," + TINY_PNG_BASE64, "cityspace/store/VND1");
        assertEquals("https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/store/VND1/pic1.png", storedUrl);

        ArgumentCaptor<Map> optionsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(uploader).upload(any(byte[].class), optionsCaptor.capture());
        assertEquals("private", optionsCaptor.getValue().get("type"));
        assertEquals("cityspace/store/VND1", optionsCaptor.getValue().get("folder"));

        assertThrows(IllegalArgumentException.class,
                () -> util.uploadIfDataUrl("data:image/gif;base64," + TINY_PNG_BASE64, "cityspace/store/VND1"));

        // Second storeFiles attempt uploads file1 cleanly and fails on file2 -> must destroy file1 with type=private
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of(
                        "secure_url", "https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/store/VND1/pic2.png",
                        "public_id", "cityspace/store/VND1/pic2"))
                .thenThrow(new RuntimeException("Second file failed"));
        when(uploader.destroy(eq("cityspace/store/VND1/pic2"), anyMap()))
                .thenReturn(Map.of("result", "ok"));

        MockMultipartFile f1 = new MockMultipartFile("files", "a.png", "image/png", TINY_PNG_BYTES);
        MockMultipartFile f2 = new MockMultipartFile("files", "b.png", "image/png", TINY_PNG_BYTES);
        assertThrows(IllegalStateException.class, () -> util.storeFiles("cityspace/store/VND1", new MockMultipartFile[] {f1, f2}));

        ArgumentCaptor<Map> destroyOptionsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(uploader).destroy(eq("cityspace/store/VND1/pic2"), destroyOptionsCaptor.capture());
        assertEquals("private", destroyOptionsCaptor.getValue().get("type"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void deleteServiceDestroysWithAssetDeliveryTypeAndSkipsLocalUrls() throws Exception {
        Cloudinary cloudinary = configuredCloudinarySpy();
        Uploader uploader = mock(Uploader.class);
        doReturn(uploader).when(cloudinary).uploader();
        when(uploader.destroy(any(), anyMap())).thenReturn(Map.of("result", "ok"));

        CloudinaryImageDeleteServiceImpl deleteService = new CloudinaryImageDeleteServiceImpl(cloudinary);
        deleteService.deleteFile("http://localhost:8081/uploads/local.png");
        verify(uploader, never()).destroy(any(), anyMap());

        deleteService.deleteFile("https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/activities/ACT1/banner.webp");
        ArgumentCaptor<Map> opts = ArgumentCaptor.forClass(Map.class);
        verify(uploader).destroy(eq("cityspace/activities/ACT1/banner"), opts.capture());
        assertEquals("private", opts.getValue().get("type"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void storePhotoAndActivityImageServicesSignUrlsOnReadAndSaveCanonical() throws Exception {
        Cloudinary cloudinary = configuredCloudinarySpy();
        Uploader uploader = mock(Uploader.class);
        doReturn(uploader).when(cloudinary).uploader();
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of(
                        "secure_url", "https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/store/VND1/gallery/g1.png",
                        "public_id", "cityspace/store/VND1/gallery/g1"));

        CloudinaryImageUtil util = new CloudinaryImageUtil(cloudinary, "private", 3600L);
        CloudinaryImageDeleteService deleteService = new CloudinaryImageDeleteServiceImpl(cloudinary);

        StorePhotoDAO storePhotoDAO = mock(StorePhotoDAO.class);
        when(storePhotoDAO.save(any(StorePhoto.class))).thenReturn(1);
        when(storePhotoDAO.findByPhotoId(any())).thenAnswer(inv -> {
            StorePhoto fetched = new StorePhoto();
            fetched.setPhotoId(inv.getArgument(0));
            fetched.setVendorId("VND1");
            fetched.setPhotoUrl("https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/store/VND1/gallery/g1.png");
            fetched.setPhotoType("GALLERY");
            return fetched;
        });
        StoreUserSyncService syncService = mock(StoreUserSyncService.class);
        StorePhotoServiceImpl storePhotoService = new StorePhotoServiceImpl(
                storePhotoDAO, util, deleteService, syncService);

        MockMultipartFile file = new MockMultipartFile("files", "g1.png", "image/png", TINY_PNG_BYTES);
        List<StorePhoto> saved = storePhotoService.createPhotos(
                "VND1", "GALLERY", 1, "ACTIVE", new MockMultipartFile[] {file});
        assertEquals(1, saved.size());
        assertTrue(saved.get(0).getPhotoUrl().startsWith("https://api.cloudinary.com/v1_1/demo-cloud/image/download?"));

        ArgumentCaptor<StorePhoto> persistedPhoto = ArgumentCaptor.forClass(StorePhoto.class);
        verify(storePhotoDAO).save(persistedPhoto.capture());
        assertEquals("https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/store/VND1/gallery/g1.png",
                persistedPhoto.getValue().getPhotoUrl());

        ActivityImageDao activityImageDao = mock(ActivityImageDao.class);
        ActivityImageServiceImpl activityImageService = new ActivityImageServiceImpl(
                activityImageDao, util, deleteService);

        ActivityImageResponse row = new ActivityImageResponse();
        row.setImageId(10L);
        row.setActivityId("ACT1");
        row.setImageUrl("https://res.cloudinary.com/demo-cloud/image/private/v1/cityspace/activities/ACT1/img1.png");
        when(activityImageDao.addImage(any(ActivityImageRequest.class))).thenReturn(row);

        List<ActivityImageResponse> uploadedActivity = activityImageService.addImages(
                "ACT1", new MockMultipartFile[] {file});
        assertEquals(1, uploadedActivity.size());
        assertTrue(uploadedActivity.get(0).getImageUrl().startsWith("https://api.cloudinary.com/v1_1/demo-cloud/image/download?"));
    }

    @Test
    void unconfiguredCloudinaryFallsBackToLocalStorageWhenAvailable() {
        Cloudinary unconfigured = new Cloudinary(ObjectUtils.asMap("cloud_name", "", "api_key", "", "api_secret", ""));
        FileStorageUtil localStorage = mock(FileStorageUtil.class);
        String dataUrl = "data:image/png;base64," + TINY_PNG_BASE64;
        when(localStorage.saveIfDataUrl(dataUrl, "cityspace/dining/CSVEN005/logo", "img"))
                .thenReturn("http://localhost:8081/uploads/cityspace/dining/CSVEN005/logo/img_1.png");

        CloudinaryImageUtil utilWithFallback = new CloudinaryImageUtil(unconfigured, "private", 3600L, localStorage);
        String stored = utilWithFallback.uploadIfDataUrl(dataUrl, "cityspace/dining/CSVEN005/logo");
        assertEquals("http://localhost:8081/uploads/cityspace/dining/CSVEN005/logo/img_1.png", stored);

        MockMultipartFile file = new MockMultipartFile("files", "menu.png", "image/png", TINY_PNG_BYTES);
        when(localStorage.storeFilesAsUrls("cityspace/menus/CSVEN005", new MockMultipartFile[] {file}))
                .thenReturn(List.of("http://localhost:8081/uploads/cityspace/menus/CSVEN005/menu.png"));
        assertEquals(
                List.of("http://localhost:8081/uploads/cityspace/menus/CSVEN005/menu.png"),
                utilWithFallback.storeFiles("cityspace/menus/CSVEN005", new MockMultipartFile[] {file})
        );

        CloudinaryImageUtil utilWithoutFallback = new CloudinaryImageUtil(unconfigured, "private", 3600L);
        assertThrows(IllegalStateException.class, () -> utilWithoutFallback.uploadIfDataUrl(dataUrl, "cityspace/dining/CSVEN005/logo"));
    }
}
