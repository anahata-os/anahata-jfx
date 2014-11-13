package com.anahata.jfx.bind.testapp;

import com.anahata.util.metamodel.MetaModel;
import com.anahata.util.metamodel.MetaModelProperty;
import java.util.List;

public class People_mm extends MetaModel {
    public static final People_mm INSTANCE = new People_mm();

    public People_mm() {
        super(People.class);
    }

    public static class people extends MetaModelProperty {
        public static final People_mm.people INSTANCE = new People_mm.people();

        public people() {
            super(People.class, List.class, "people");
        }
    }
}
