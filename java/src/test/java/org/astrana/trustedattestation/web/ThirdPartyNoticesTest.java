package org.astrana.trustedattestation.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import org.astrana.trustedattestation.contract.Attribution;
import org.astrana.trustedattestation.service.LocalizationSettings;
import org.junit.jupiter.api.Test;

/**
 * The third-party notices the build writes into the jar's static resources, and the licence page's link to them.
 *
 * <p>The notices are generated from the dependencies the build resolved, so what is pinned here is that the file is
 * packaged where the server serves it from, that it names every library the server ships at the version it ships, and
 * that it carries the texts the licences require: the MySQL driver's whole licence with the GNU General Public License
 * and the Universal FOSS Exception, the licence texts and copyright lines of components that ship none, and
 * Bootstrap's notice for the compiled stylesheet.
 *
 * <p>The versions come from the runtime class path, which the Maven build writes to a file, so a dependency update
 * that changes a library's version needs no change here.
 */
class ThirdPartyNoticesTest {

    private static final String NOTICES = "static/THIRD-PARTY-NOTICES.txt";

    /** The runtime class path, which the build writes before it generates the notices from the same list. */
    private static final Path CLASS_PATH = Path.of("target", "third-party-class-path.txt");

    @Test
    void theNoticesOpenWithTheProjectsOwnCopyrightAndLicence() throws IOException {
        assertThat(notices()).contains(new Attribution().licenseNotice());
    }

    @Test
    void everyLibraryTheServerShipsIsInTheNoticesAtItsVersion() throws IOException {
        String notices = notices();

        assertThat(shipped())
                .isNotEmpty()
                .allSatisfy(library -> assertThat(notices).contains("\n" + library + " ("));
    }

    @Test
    void theMySqlDriversLicenceIsReproducedInFullWithWhereToGetTheSource() throws IOException {
        assertThat(notices())
                .contains(shipped("mysql-connector-j") + " (com.mysql:mysql-connector-j)")
                .contains("Licence: GPL-2.0-only WITH Universal-FOSS-exception-1.0")
                .contains("GNU General Public License Version 2.0, June 1991")
                .contains("The Universal FOSS Exception, Version 1.0")
                .contains("Source: https://github.com/mysql/mysql-connector-j");
    }

    @Test
    void aLicenceNamedWithoutItsTextIsGivenInFull() throws IOException {
        // Logback ships no licence text and is offered under the Eclipse Public License 2.0 or the LGPL, so the
        // notice names the first and reproduces it from the repository's own copy. ASM ships neither its licence
        // nor its copyright line, so both come from the repository.
        assertThat(notices())
                .contains(shipped("logback-classic") + " (ch.qos.logback:logback-classic)")
                .contains("Licence: EPL-2.0, chosen from EPL-2.0, LGPL-2.1-only")
                .contains("Eclipse Public License - v 2.0")
                .contains(shipped("asm") + " (org.ow2.asm:asm)\n"
                        + "Licence: BSD-3-Clause\nCopyright (c) 2000-2011 INRIA, France Telecom")
                .contains("Neither the name of the copyright holder");
    }

    @Test
    void theCompiledStylesheetCarriesBootstrapsNotice() throws IOException {
        assertThat(notices()).contains("Bootstrap 5.3.8").contains("Copyright (c) 2011-2025 The Bootstrap Authors");
    }

    @Test
    void theLicencePageLinksToTheNotices() {
        LocalizationSettings english = new LocalizationSettings(
                List.of("en"), TemplateRendering.STRINGS.supportedLocales(), "en", Map.of("en", "English"));

        String page = TemplateRendering.render("license", "/license", english, "en", Map.of());

        assertThat(page).contains("href=\"/THIRD-PARTY-NOTICES.txt\"");
    }

    /**
     * "artifactId version" for each library in the executable jar. The local repository lays a jar out as
     * artifactId/version/file, and the build leaves Spring Boot's starters out because they only gather dependencies.
     */
    private static List<String> shipped() throws IOException {
        List<String> shipped = new ArrayList<>();
        for (String entry : Files.readString(CLASS_PATH).trim().split(File.pathSeparator)) {
            Path jar = Path.of(entry);
            if (!isStarter(jar)) {
                Path version = jar.getParent();
                shipped.add(version.getParent().getFileName() + " " + version.getFileName());
            }
        }
        return shipped;
    }

    /** "artifactId version" for the shipped library with this artifactId. */
    private static String shipped(String artifactId) throws IOException {
        return shipped().stream()
                .filter(library -> library.startsWith(artifactId + " "))
                .findFirst()
                .orElseThrow();
    }

    /**
     * Whether the jar is a Spring Boot starter. build/ThirdPartyNotices.java applies the same rule, and the rule is
     * repeated here because that file is a program the Maven build runs, which the tests cannot call.
     */
    private static boolean isStarter(Path jar) throws IOException {
        try (JarFile file = new JarFile(jar.toFile())) {
            Manifest manifest = file.getManifest();
            return manifest != null
                    && "dependencies-starter"
                            .equals(manifest.getMainAttributes().getValue("Spring-Boot-Jar-Type"));
        }
    }

    private static String notices() throws IOException {
        try (InputStream in = ThirdPartyNoticesTest.class.getClassLoader().getResourceAsStream(NOTICES)) {
            assertThat(in).as(NOTICES + " is packaged").isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
