package com.anahata.jfx.message;

import javafx.scene.Node;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * A message context for clearing controls. A control itself cannot be passed around because CDI 1.0 events (at least
 * in WELD 1.1) don't handle parameterized type classes, so a control with a parameterized type will cause an
 * exception.
 * 
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@AllArgsConstructor
@Getter
public class JfxMessageClearContext {
    private Node node;
}
