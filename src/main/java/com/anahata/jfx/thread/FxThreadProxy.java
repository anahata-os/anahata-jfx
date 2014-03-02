/*
 *  Copyright © - 2014 Anahata Technologies.
 */
package com.anahata.jfx.thread;

import java.lang.ref.SoftReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import javafx.application.Platform;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * Invocation handler that invokes a method in the JavaFX thread when not running on the fx thread.
 *
 * @author Pablo Rodriguez Pina <pablo@anahata-it.com.au>
 */
@Slf4j
@NoArgsConstructor
public class FxThreadProxy<T> implements InvocationHandler {
    /**
     * The delegate.
     */
    private SoftReference<T> delegate;

    private FxThreadProxy(T delegate) {
        setDelegate(delegate);
    }

    public void setDelegate(T delegate) {
        this.delegate = new SoftReference(delegate);
    }

    public T getDelegate() {
        return delegate != null ? delegate.get() : null;
    }

    @Override
    public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {

        if (method.getDeclaringClass().equals(Object.class)) {
            //to allow toString at least
            return doInvoke(proxy, method, args);
        } else if (Platform.isFxApplicationThread()) {
            return doInvoke(proxy, method, args);
        } else {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    try {
                        log.debug("Invoking {} in listener {} with args {}", method.getName(), delegate, args);
                        doInvoke(proxy, method, args);
                    } catch (Throwable e) {
                        log.error(
                                "Exception Invoking " + method.getName()
                                + " in listener " + delegate
                                + " with args " + args, e);
                    }
                }
            });
        }

        return null;
    }

    public Object doInvoke(Object proxy, final Method method, final Object[] args) throws Throwable {
        log.debug("Invoking {} in listener {} with args {}", method.getName(), getDelegate(), args);
        Object target = getDelegate();
        if (target != null) {
            return method.invoke(target, args);
        } else if (delegate != null) {
            log.warn("listener not set for invoking {} with args {}", delegate, args);
        } else {
            log.warn("listener has been garbage collected when attempting to invoke {} with args {}", delegate, args);
        }

        return null;
    }

    /**
     * Convenience method to create a new proxy instance specifying the interface and the handler.
     *
     * @param <T>
     * @param clazz
     * @param delegate
     * @return
     */
    public static <T> T newInstance(Class<T> clazz, T delegate) {
        T proxy = (T)Proxy.newProxyInstance(clazz.getClassLoader(),
                new Class[]{clazz},
                new FxThreadProxy(delegate)
        );
        return proxy;
    }
}
