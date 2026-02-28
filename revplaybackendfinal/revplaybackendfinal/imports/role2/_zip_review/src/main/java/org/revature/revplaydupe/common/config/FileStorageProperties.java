package org.revature.revplaydupe.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "revplay.upload")
public class FileStorageProperties {
    private String baseDir;
    private String songsDir;
    private String podcastsDir;
    private String imagesDir;
}
