/*
 * Copyright 2026 OpenAPI-Generator Contributors (https://openapi-generator.tech)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.openapitools.codegen.kotlin;

import org.openapitools.codegen.DefaultGenerator;
import org.openapitools.codegen.config.CodegenConfigurator;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.openapitools.codegen.TestUtils.assertFileContains;
import static org.openapitools.codegen.TestUtils.assertFileNotContains;

public class KotlinClientParentWithoutDiscriminatorTest {

    @Test
    public void dataClassesAreNotExtendedIfTheSpecHasTheExtension() throws IOException {
        Path child = generate(Map.of()).resolve("models/Child.kt");

        assertFileContains(child, "val id: kotlin.Int,", "val name: kotlin.String? = null");
        assertFileNotContains(child, "override val id", ": Base");
    }

    @Test
    public void dataClassesAreNotExtendedIfTheNormalizerAddsTheExtension() throws IOException {
        Path leaf = generate(Map.of("REF_AS_PARENT_IN_ALLOF", "true")).resolve("models/Leaf.kt");

        assertFileContains(leaf, "val id: kotlin.Int,", "val name: kotlin.String? = null");
        assertFileNotContains(leaf, "override val id", ": Root");
    }

    @Test
    public void parentsWithDiscriminatorAreStillImplemented() throws IOException {
        Path models = generate(Map.of("REF_AS_PARENT_IN_ALLOF", "true")).resolve("models");

        assertFileContains(models.resolve("Pet.kt"), "interface Pet {");
        assertFileContains(models.resolve("Dog.kt"), "override val kind: kotlin.String,", ") : Pet");
    }

    private static Path generate(Map<String, String> normalizerRules) throws IOException {
        Path output = Files.createTempDirectory("kotlin-client");
        output.toFile().deleteOnExit();
        CodegenConfigurator configurator = new CodegenConfigurator()
                .setGeneratorName("kotlin")
                .setInputSpec("src/test/resources/3_0/kotlin/parent-without-discriminator.yaml")
                .setOutputDir(output.toString());
        normalizerRules.forEach(configurator::addOpenapiNormalizer);
        new DefaultGenerator(false).opts(configurator.toClientOptInput()).generate();
        return output.resolve("src/main/kotlin/org/openapitools/client");
    }
}
