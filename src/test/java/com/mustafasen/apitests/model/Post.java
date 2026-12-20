package com.mustafasen.apitests.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * /posts kaynağının veri modeli. Hem istek gövdesi (request body) olarak gönderilir,
 * hem de cevaptan nesneye dönüştürülerek (deserialization) doğrulanır.
 *
 * @param id     sunucunun atadığı kimlik; yeni kayıt gönderirken null bırakılır
 * @param userId gönderiyi yazan kullanıcı
 * @param title  başlık
 * @param body   içerik
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record Post(Integer id, Integer userId, String title, String body) {

    /** id'si olmayan, sunucuya gönderilecek yeni bir gönderi oluşturur. */
    public static Post newPost(int userId, String title, String body) {
        return new Post(null, userId, title, body);
    }
}
