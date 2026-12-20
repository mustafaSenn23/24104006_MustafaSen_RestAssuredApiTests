package com.mustafasen.apitests.data;

import com.mustafasen.apitests.model.Post;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Testlerde kullanılan sabit ve üretilen test verileri.
 * Sihirli sayıların (magic number) testlerin içine dağılmasını engeller.
 */
public final class TestData {

    /** JSONPlaceholder'da var olan, değişmeyen kayıtlar. */
    public static final int EXISTING_POST_ID = 1;
    public static final int EXISTING_USER_ID = 1;
    public static final String EXISTING_USER_NAME = "Leanne Graham";
    public static final String EXISTING_USER_EMAIL = "Sincere@april.biz";

    /** Servisteki sabit kayıt sayıları. */
    public static final int TOTAL_POST_COUNT = 100;
    public static final int POSTS_PER_USER = 10;
    public static final int TOTAL_USER_COUNT = 10;

    /** Hiçbir zaman var olmayacak bir kimlik (negatif senaryolar için). */
    public static final int NON_EXISTING_POST_ID = 999_999;

    /** POST sonrası servisin yeni kayda atadığı kimlik (servis veriyi kalıcı saklamaz). */
    public static final int NEXT_POST_ID = 101;

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private TestData() {
    }

    /** Her çalıştırmada benzersiz başlığa sahip yeni bir gönderi üretir. */
    public static Post uniquePost() {
        String stamp = LocalDateTime.now().format(STAMP);
        return Post.newPost(
                EXISTING_USER_ID,
                "Rest Assured regresyon testi " + stamp,
                "Bu gönderi otomatik test tarafından oluşturuldu.");
    }
}
