package com.lloyds;
import static io.cucumber.core.options.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.core.options.Constants.PLUGIN_PROPERTY_NAME;
import io.cucumber.junit.CucumberOptions;
import io.cucumber.junit.platform.engine.Cucumber;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;
import org.springframework.boot.test.context.SpringBootTest;
@Cucumber
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@CucumberOptions(
        features = "src/test/resources/features/auth.feature",
        glue = "com.lloyds"
)
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("com/lloyds")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.lloyds")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "io.cucumber.core.plugin.SerenityReporterParallel," +
        "pretty,timeline:target/test-results/timeline")
public class RunCucumberTest {
}
