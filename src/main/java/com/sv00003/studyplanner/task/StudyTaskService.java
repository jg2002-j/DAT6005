package com.sv00003.studyplanner.task;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@ApplicationScoped
public class StudyTaskService {

    private final Map<UUID, StudyTask> tasks = new ConcurrentHashMap<>();
    private final Counter createdCounter;
    private final Counter completedCounter;

    public StudyTaskService(MeterRegistry registry) {
        this.createdCounter = registry.counter("study.tasks.created");
        this.completedCounter = registry.counter("study.tasks.completed");
        Gauge.builder("study.tasks.current", tasks, Map::size)
                .description("Current number of study tasks")
                .register(registry);
    }

    public StudyTask create(CreateStudyTaskRequest request) {
        StudyTask task = new StudyTask(
                UUID.randomUUID(),
                request.title().trim(),
                request.module().trim().toUpperCase(Locale.ROOT),
                request.dueDate(),
                false,
                Instant.now()
        );
        tasks.put(task.id(), task);
        createdCounter.increment();
        return task;
    }

    public List<StudyTask> findAll() {
        return tasks.values().stream()
                .sorted(Comparator.comparing(StudyTask::createdAt))
                .toList();
    }

    public StudyTask findById(UUID id) {
        StudyTask task = tasks.get(id);
        if (task == null) {
            throw new StudyTaskNotFoundException(id);
        }
        return task;
    }

    public StudyTask complete(UUID id) {
        AtomicBoolean transitioned = new AtomicBoolean();
        StudyTask completed = tasks.compute(id, (key, task) -> {
            if (task == null) {
                throw new StudyTaskNotFoundException(key);
            }
            if (task.completed()) {
                return task;
            }
            transitioned.set(true);
            return new StudyTask(
                    task.id(),
                    task.title(),
                    task.module(),
                    task.dueDate(),
                    true,
                    task.createdAt()
            );
        });
        if (transitioned.get()) {
            completedCounter.increment();
        }
        return completed;
    }

    public void delete(UUID id) {
        if (tasks.remove(id) == null) {
            throw new StudyTaskNotFoundException(id);
        }
    }

    public TaskSummary summary() {
        long completed = tasks.values().stream()
                .filter(StudyTask::completed)
                .count();
        return new TaskSummary(tasks.size(), completed, tasks.size() - completed);
    }

    void clear() {
        tasks.clear();
    }
}
