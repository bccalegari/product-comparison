package com.mercadolivre.productcomparison.repository;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercadolivre.productcomparison.exception.InvalidJsonException;
import com.mercadolivre.productcomparison.exception.JsonNotExistsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Component
@Slf4j
@RequiredArgsConstructor
public class JsonLoader<T> {
    private final ObjectMapper objectMapper;

    public Stream<T> execute(String path, Class<T> clazz) {
        var inputStream = loadJson(path);
        var factory = objectMapper.getFactory();

        try {
            var parser = factory.createParser(inputStream);
            var iterator = objectMapper.readValues(parser, clazz);

            parser.nextToken();

            if (isJsonEmpty(parser)) {
                closeQuietly(parser, inputStream);
                return Stream.empty();
            }

            return StreamSupport.stream(
                    Spliterators.spliteratorUnknownSize(
                            new Iterator<T>() {
                                @Override
                                public boolean hasNext() {
                                    try {
                                        return iterator.hasNext();
                                    } catch (Exception e) {
                                        log.error("Error parsing JSON file: {}", path, e);
                                        throw new InvalidJsonException();
                                    }
                                }

                                @Override
                                public T next() {
                                    try {
                                        return iterator.next();
                                    } catch (Exception e) {
                                        log.error("Error parsing JSON file: {}", path, e);
                                        throw new InvalidJsonException();
                                    }
                                }
                            },
                            Spliterator.ORDERED
                    ),
                    false
            ).onClose(() -> closeQuietly(parser, inputStream));
        } catch (Exception e) {
            closeQuietly(inputStream);
            log.error("Error reading JSON file: {}", path, e);
            throw new InvalidJsonException();
        }
    }
    private Boolean isJsonEmpty(JsonParser parser) throws IOException {
        return parser.nextToken() == JsonToken.END_ARRAY;
    }

    private InputStream loadJson(String path) {
        var inputStream = getClass().getClassLoader().getResourceAsStream(path);
        if (inputStream == null) {
            log.error("Products JSON file not found at path: {}", path);
            throw new JsonNotExistsException();
        }
        return inputStream;
    }

    private void closeQuietly(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            try {
                if (resource != null) resource.close();
            } catch (Exception e) {
                log.warn("Error closing resource", e);
            }
        }
    }
}
