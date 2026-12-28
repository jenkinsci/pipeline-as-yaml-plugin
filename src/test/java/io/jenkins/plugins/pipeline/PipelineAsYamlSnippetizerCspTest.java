package io.jenkins.plugins.pipeline;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlTextArea;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class PipelineAsYamlSnippetizerCspTest {

    @Test
    void snippetizerAvoidsInlineJavaScriptAndConvertsYaml(JenkinsRule j) throws Exception {
        try (JenkinsRule.WebClient wc = j.createWebClient()) {
            HtmlPage page = wc.goTo("payConverter");

            List<DomElement> inlineScripts = page.getByXPath("//script[not(@src) and normalize-space(.) != '']");
            assertTrue(inlineScripts.isEmpty(), "Expected no non-empty inline <script> blocks");

            List<DomElement> inlineHandlers =
                    page.getByXPath("//*[@onclick or @onchange or @onkeypress or @onload or @onsubmit]");
            assertTrue(inlineHandlers.isEmpty(), "Expected no inline event handler attributes");

            HtmlTextArea payTextArea = page.getHtmlElementById("pipelinePayTextArea");
            HtmlTextArea decTextArea = page.getHtmlElementById("pipelineDecTextArea");
            HtmlElement convertButton = page.getHtmlElementById("convertToDecButton");
            HtmlElement validateButton = page.getHtmlElementById("parseAndValidatePay");
            DomElement validateResponse = page.getHtmlElementById("validateResponse");

            assertNotNull(payTextArea);
            assertNotNull(decTextArea);
            assertNotNull(convertButton);
            assertNotNull(validateButton);
            assertNotNull(validateResponse);

            payTextArea.setText(
                    "pipeline:\n  agent:\n    any:\n  stages:\n    - stage: Test\n      steps:\n        - echo \"hello\"\n");
            convertButton.click();
            wc.waitForBackgroundJavaScript(5000);

            String converted = decTextArea.getText();
            assertTrue(converted.contains("pipeline {"), "Expected Declarative Pipeline output, got: " + converted);

            validateButton.click();
            wc.waitForBackgroundJavaScript(5000);

            String validationMessage = validateResponse.getTextContent().trim();
            assertFalse(validationMessage.isEmpty(), "Expected validation response text after clicking Validate");
        }
    }
}
