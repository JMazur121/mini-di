package com.yourname.di.classes;

import com.yourname.di.Inject;

public class AmbiguousClass {

    @Inject
    public AmbiguousClass(String s) {
    }

    @Inject
    public AmbiguousClass(Integer i) {
    }
}
