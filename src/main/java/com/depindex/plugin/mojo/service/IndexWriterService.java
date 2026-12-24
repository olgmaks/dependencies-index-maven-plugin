package com.depindex.plugin.mojo.service;

import com.depindex.plugin.mojo.model.DependencyInfo;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class IndexWriterService {

    private final File outputDirectory;
    private final String outputFileName;
    private final JsonMapper mapper;

    public IndexWriterService(String outputDirectory, String outputFileName) {
        this.outputDirectory = new File(outputDirectory);
        this.outputFileName = outputFileName;
        this.mapper = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .build();
    }

    public void write(List<DependencyInfo> dependencies) throws IOException {
        if (!outputDirectory.exists()) {
            outputDirectory.mkdirs();
        }

        File output = new File(outputDirectory, outputFileName);

        try (FileWriter writer = new FileWriter(output)) {
            List<?> jsonList = dependencies.stream()
                    .map(DependencyInfo::toMap)
                    .toList();
            mapper.writeValue(writer, jsonList);
        }
    }

    public File getOutputFile() {
        return new File(outputDirectory, outputFileName);
    }
}
