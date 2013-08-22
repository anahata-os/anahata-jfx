package com.anahata.jfx.binding;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.adapter.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

/**
 * Link JavaFX properties to JavaBeans. Keep track of them all, add listeners to refresh change events appropriately.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class JavaBeanBinder {
    private List<ReadOnlyJavaBeanProperty> props = new ArrayList<>();
    
    public ReadOnlyJavaBeanStringProperty roStringProp(Object bean, String propName) {
        try {
            ReadOnlyJavaBeanStringProperty prop = ReadOnlyJavaBeanStringPropertyBuilder.create().bean(bean).name(propName).build();
            prop.addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> ov, String oldValue, String newValue) {
                    refresh();
                }
            });
            props.add(prop);
            return prop;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
    
    public JavaBeanStringProperty stringProp(Object bean, String propName) {
        try {
            JavaBeanStringProperty prop = JavaBeanStringPropertyBuilder.create().bean(bean).name(propName).build();
            prop.addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> ov, String oldValue, String newValue) {
                    refresh();
                }
            });
            props.add(prop);
            return prop;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
    
    public JavaBeanIntegerProperty integerProp(Object bean, String propName) {
        try {
            JavaBeanIntegerProperty prop = JavaBeanIntegerPropertyBuilder.create().bean(bean).name(propName).build();
            prop.addListener(new ChangeListener<Number>() {
                @Override
                public void changed(ObservableValue<? extends Number> ov, Number oldValue, Number newValue) {
                    refresh();
                }
            });
            props.add(prop);
            return prop;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
    
    public JavaBeanLongProperty longProp(Object bean, String propName) {
        try {
            JavaBeanLongProperty prop = JavaBeanLongPropertyBuilder.create().bean(bean).name(propName).build();
            prop.addListener(new ChangeListener<Number>() {
                @Override
                public void changed(ObservableValue<? extends Number> ov, Number oldValue, Number newValue) {
                    refresh();
                }
            });
            props.add(prop);
            return prop;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
    
    public JavaBeanObjectProperty objectProp(Object bean, String propName) {
        try {
            JavaBeanObjectProperty prop = JavaBeanObjectPropertyBuilder.create().bean(bean).name(propName).build();
            prop.addListener(new ChangeListener() {
                @Override
                public void changed(ObservableValue ov, Object oldValue, Object newValue) {
                    refresh();
                }
            });
            props.add(prop);
            return prop;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
    
    private void refresh() {
        for (ReadOnlyJavaBeanProperty prop : props) {
            prop.fireValueChangedEvent();
        }
    }
}
