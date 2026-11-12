package com.codemind.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class GitCloneServiceTest {

    @TempDir
    Path workspace;

    @Test
    void deletesWorkspaceContainingReadOnlyFiles() throws IOException {
        // Mirrors what git leaves behind: pack files under .git/objects/pack are marked read-only.
        Path repo = workspace.resolve("repos").resolve("project-1");
        Path packDir = Files.createDirectories(repo.resolve(".git/objects/pack"));
        Path pack = Files.writeString(packDir.resolve("pack-abc.pack"), "pack");
        Path idx = Files.writeString(packDir.resolve("pack-abc.idx"), "idx");
        Files.writeString(repo.resolve("README.md"), "readme");
        assertThat(pack.toFile().setWritable(false)).isTrue();
        assertThat(idx.toFile().setWritable(false)).isTrue();
        assertThat(Files.isWritable(pack)).isFalse();

        GitCloneService.deleteRecursively(repo);

        assertThat(repo).doesNotExist();
        assertThat(workspace.resolve("repos")).exists();
    }
}
