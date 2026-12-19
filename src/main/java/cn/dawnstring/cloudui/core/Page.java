package cn.dawnstring.cloudui.core;

import java.awt.Color;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;

/** 只接受受信任的本地模板。标签各出现一次，按标签名取样式。 */
public final class Page {
    private final Map<String,String> labels = new HashMap<>();
    private final Map<String,String> styles = new HashMap<>();

    public static Page demo() {
        return new Page(resource("demo.html"), resource("demo.css"));
    }

    private static String resource(String name) {
        try (var in = Page.class.getResourceAsStream("/assets/cloudui/ui/" + name)) {
            if (in == null) throw new IllegalStateException(name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Page(String html, String css) {
        try {
            var factory = DocumentBuilderFactory.newDefaultInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var root = factory.newDocumentBuilder()
                    .parse(new InputSource(new StringReader(html))).getDocumentElement();
            if (!root.getTagName().equals("section")) throw new IllegalArgumentException("section");
            var children = root.getChildNodes();
            List<String> tags = new ArrayList<>();
            for (int i = 0; i < children.getLength(); i++) {
                if (children.item(i) instanceof org.w3c.dom.Element el) {
                    tags.add(el.getTagName());
                    labels.put(el.getTagName(), el.getTextContent().strip());
                }
            }
            if (!tags.equals(List.of("small","h1","p","button"))) throw new IllegalArgumentException(tags.toString());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid CloudUI template", e);
        }
        var rules = Pattern.compile("([a-z0-9:]+)\\s*\\{([^{}]*)}").matcher(css);
        while (rules.find()) {
            for (String part : rules.group(2).split(";")) {
                if (part.isBlank()) continue;
                String[] pair = part.split(":", 2);
                if (pair.length != 2) throw new IllegalArgumentException(part);
                styles.put(rules.group(1) + "." + pair[0].strip(), pair[1].strip());
            }
        }
    }

    public String text(String tag) { return labels.get(tag); }
    public Color color(String key) { return Color.decode(styles.get(key)); }
    public int px(String key) {
        String value = styles.get(key);
        if (value == null || !value.matches("[0-9]{1,2}px")) throw new IllegalArgumentException(key);
        return Integer.parseInt(value.substring(0, value.length()-2));
    }
}
