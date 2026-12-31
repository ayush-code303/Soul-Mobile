package app.buddy.assistant;

/** Single source of the app version; read by build.sh and app/build.gradle.kts. */
final class BuildInfo {
    // Public release version restarted at 1.0 for open-source / Orion Store launch.
    // Never lower VERSION_CODE: Android requires strictly higher codes to install updates in place.
    static final String VERSION = "1.1";
    static final int VERSION_CODE = 106;

    private BuildInfo() {
    }
}
