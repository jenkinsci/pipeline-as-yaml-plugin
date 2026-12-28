Behaviour.specify("#convertToDecButton", "pipeline-as-yaml-convert", 0, function (element) {
    element.addEventListener("click", function () {
        var pipelineText = document.getElementById("pipelinePayTextArea").value;
        pipelineAsYamlSnippetizer.convertToDec(pipelineText, function (t) {
            document.getElementById("pipelineDecTextArea").value = t.responseObject();
        });
    });
});

Behaviour.specify("#parseAndValidatePay", "pipeline-as-yaml-validate", 0, function (element) {
    element.addEventListener("click", function () {
        var pipelineText = document.getElementById("pipelinePayTextArea").value;
        pipelineAsYamlSnippetizer.parseAndValidatePay(pipelineText, function (t) {
            document.getElementById("validateResponse").textContent = t.responseObject();
        });
    });
});
