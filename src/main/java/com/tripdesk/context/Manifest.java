package com.tripdesk.context;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** A list of jobs on disk. After a crash, only the unfinished ones run again. */
public class Manifest {

    private final Path folder;
    private final List<String> jobs;

    public Manifest(Path folder, String... jobs) {
        this.folder = folder;
        this.jobs = List.of(jobs);
    }

    /** Written in one move, so a crash can't leave half a file that looks finished. */
    public void finished(String job, String findings) {
        try {
            Path draft = Files.writeString(folder.resolve(job + ".tmp"), findings);
            Files.move(draft, file(job));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<String> stillToDo() {
        return jobs.stream().filter(j -> !Files.exists(file(j))).toList();
    }

    private Path file(String job) {
        return folder.resolve(job + ".md");
    }
}
