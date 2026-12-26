package com.se430.hms.report;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Reads the measured percentages from the XML report written by JaCoCo. */
class CoverageReport {

    /** Covered and total number of one JaCoCo counter. */
    record Counter(int covered, int total) {

        Counter plus(Counter other) {
            return new Counter(covered + other.covered, total + other.total);
        }

        String percent() {
            return total == 0 ? "n/a" : String.format(Locale.ROOT, "%.1f%%", 100.0 * covered / total);
        }

        @Override
        public String toString() {
            return total == 0 ? "no branches" : "%s (%d/%d)".formatted(percent(), covered, total);
        }
    }

    private final Element report;

    CoverageReport(Path xmlFile) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        Document document = factory.newDocumentBuilder().parse(xmlFile.toFile());
        report = document.getDocumentElement();
    }

    Counter total(String type) {
        return counter(report, type);
    }

    List<String> packages() {
        return children(report, "package").stream().map(element -> element.getAttribute("name")).toList();
    }

    Counter ofPackage(String name, String type) {
        return children(report, "package").stream()
                .filter(element -> element.getAttribute("name").equals(name))
                .map(element -> counter(element, type))
                .findFirst().orElseThrow();
    }

    /** @param function class and method name, such as {@code AuthService.login} */
    Counter ofFunction(String function, String type) {
        String className = function.substring(0, function.indexOf('.'));
        String methodName = function.substring(function.indexOf('.') + 1);
        List<Element> methods = children(report, "package").stream()
                .flatMap(element -> children(element, "class").stream())
                .filter(element -> element.getAttribute("name").endsWith("/" + className))
                .flatMap(element -> children(element, "method").stream())
                .filter(element -> element.getAttribute("name").equals(methodName))
                .toList();
        if (methods.isEmpty()) {
            throw new IllegalArgumentException("Unknown function: " + function);
        }
        return methods.stream().map(method -> counter(method, type)).reduce(new Counter(0, 0), Counter::plus);
    }

    private static Counter counter(Element parent, String type) {
        return children(parent, "counter").stream()
                .filter(element -> element.getAttribute("type").equals(type))
                .map(element -> {
                    int covered = Integer.parseInt(element.getAttribute("covered"));
                    return new Counter(covered, covered + Integer.parseInt(element.getAttribute("missed")));
                })
                .findFirst().orElse(new Counter(0, 0));
    }

    private static List<Element> children(Element parent, String tag) {
        List<Element> result = new ArrayList<>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element element && element.getTagName().equals(tag)) {
                result.add(element);
            }
        }
        return result;
    }
}
