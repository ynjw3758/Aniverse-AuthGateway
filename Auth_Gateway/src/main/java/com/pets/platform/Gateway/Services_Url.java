package com.pets.platform.Gateway;

import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class Services_Url {
    private final Map<String, String> serviceMap = Map.of(
            //"profile", "http://localhost:8081/profile", 추후에 분리 작업 필요
            "chat", "http://localhost:8089/Pets-social/Chat/",
            "note", "http://localhost:8082/Pets-social/Note/",
            "search", "http://localhost:8088/Pets-social/Search/",
            "upload", "http://localhost:8081/Pets-social/upload/",
            "reaction", "http://localhost:8090/Pets-social/React/",
            "common","http://localhost:8083/Pets-social/Common/"
        );

        public String getUrl(String service) {
            return Optional.ofNullable(serviceMap.get(service))
                    .orElseThrow(() -> new IllegalArgumentException("Unknown service: " + service));
        }

}
