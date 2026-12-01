# Jenkins container

This custom image adds Docker CLI, Docker Buildx, Docker Compose and Ansible to the official Jenkins LTS Java 21 image.

Buildx is required because the application Dockerfile uses BuildKit cache mounts:

```dockerfile
RUN --mount=type=cache,target=/root/.m2 ...
```

The Jenkins pipeline uses `docker buildx build --load` so BuildKit performs the build and the resulting image is loaded into the Docker daemon for the smoke test.

After completing the Jenkins setup wizard:

1. Select **Install suggested plugins**.
2. Open **Manage Jenkins → Plugins → Available plugins**.
3. Ensure every plugin in `plugins.txt` is installed.
4. Restart Jenkins if requested.

The plugin installation deliberately occurs through Jenkins rather than during `docker build`. This avoids embedding update-centre state in the image and allows corporate certificate settings to be handled by the running Jenkins instance.

If Jenkins cannot reach its update centre, resolve the trusted corporate certificate with the VM administrator. Do not disable TLS certificate validation.
