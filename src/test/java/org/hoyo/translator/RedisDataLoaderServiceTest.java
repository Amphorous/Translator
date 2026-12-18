package org.hoyo.translator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hoyo.translator.loading.AssetFetchService;
import org.hoyo.translator.loading.DataLoadingStatus;
import org.hoyo.translator.loading.DataPaths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.io.IOException;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class RedisDataLoaderServiceTest {

    @Test
    @SuppressWarnings("unchecked")
    void aFailedDownloadIsNotReportedAsARedisFailure(CapturedOutput output) throws IOException {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        when(values.setIfAbsent(any(), any(), any(Duration.class))).thenReturn(true);
        AssetFetchService fetch = mock(AssetFetchService.class);
        doThrow(new IOException("connect timed out")).when(fetch).fetchLatest();
        DataLoadingStatus status = new DataLoadingStatus();

        new RedisDataLoaderService(redis, new ObjectMapper(), status, Runnable::run,
                mock(DataPaths.class), fetch).refreshData();

        assertThat(output).contains("Could not download the latest game files")
                .doesNotContain("Redis data import check failed");
        assertThat(status.getLastError()).contains("download").contains("connect timed out");
        assertThat(status.isLoading()).isFalse();
    }
}
