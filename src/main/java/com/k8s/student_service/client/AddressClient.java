package com.k8s.student_service.client;

import com.k8s.student_service.dto.AddressResponse;
import com.k8s.student_service.dto.StudentAddressRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class AddressClient {
    private final RestClient client;

    public AddressClient(@Value("${address-service.url}") String url) {
        this.client = RestClient.builder().baseUrl(url).build();
    }

    public AddressResponse findByStudentId(Long studentId) {
        log.debug("Requesting address for student {}", studentId);
        try {
            return client.get().uri("/api/addresses/student/{id}", studentId).retrieve().body(AddressResponse.class);
        } catch (RuntimeException ex) {
            log.warn("Address Service unavailable while reading address for student {}", studentId, ex);
            return null;
        }
    }

    public AddressResponse create(Long studentId, StudentAddressRequest a) {
        log.info("Creating address for student {}", studentId);
        return client.post().uri("/api/addresses").body(new AddressRequest(studentId, a.city(), a.state(), a.country(), a.pincode())).retrieve().body(AddressResponse.class);
    }

    public AddressResponse update(Long studentId, StudentAddressRequest a) {
        log.info("Updating address for student {}", studentId);
        AddressResponse current = findByStudentId(studentId);
        if (current == null) return create(studentId, a);
        return client.put().uri("/api/addresses/{id}", current.id()).body(new AddressRequest(studentId, a.city(), a.state(), a.country(), a.pincode())).retrieve().body(AddressResponse.class);
    }

    private record AddressRequest(Long studentId, String city, String state, String country, String pincode) {
    }
}
