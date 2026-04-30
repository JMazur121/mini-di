package com.yourname.di;

import com.yourname.di.classes.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContainerTest {

    @Test
    void register_registeringNull_throwsException() {
        //given
        Container container = new Container();

        //then
        assertThatThrownBy(() -> container.register(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void register_registeringSameClassTwice_throwsIllegalStateException() {
        //given
        Container container = new Container();
        Class<Foo> fooClass = Foo.class;
        container.register(fooClass);

        //then
        assertThatThrownBy(() -> container.register(fooClass))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate registration, class: " + fooClass + " is already registered");
    }

    @Test
    void register_registeringClassWithoutInjectAnnotation_throwsIllegalStateException() {
        //given
        Container container = new Container();
        Class<Bar> barClass = Bar.class;

        //then
        assertThatThrownBy(() -> container.register(barClass))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Class: " + barClass + " has no @Inject constructor");
    }

    @Test
    void register_registeringClassWithAmbiguousInjectAnnotation_throwsIllegalStateException() {
        //given
        Container container = new Container();
        Class<AmbiguousClass> ambiguousClassClass = AmbiguousClass.class;

        //then
        assertThatThrownBy(() -> container.register(ambiguousClassClass))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Ambiguous register call, class " + ambiguousClassClass + " has many constructors annotated with @Inject");
    }

    @Test
    void register_registeringClassWithAnnotatedNoArgsConstructor_classIsRegistered() {
        //given
        Container container = new Container();

        //when
        container.register(Foo.class);

        //then
        assertThat(container.isRegistered(Foo.class)).isTrue();
    }

    @Test
    void resolve_calledWithNull_throwsException() {
        //given
        Container container = new Container();
        //then
        assertThatThrownBy(() -> container.resolve(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void resolve_classIsNotRegistered_throwsIllegalStateException() {
        //given
        Container container = new Container();
        Class<Foo> fooClass = Foo.class;

        //then
        assertThatThrownBy(() -> container.resolve(fooClass))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Class: " + fooClass + " was not registered");
    }

    @Test
    void isRegistered_cleanContainerWithNothingRegistered_returnsFalse() {
        //given
        Container container = new Container();

        //when
        boolean registered = container.isRegistered(Foo.class);

        //then
        assertThat(registered).isFalse();
    }

    @Test
    void resolve_classIsRegistered_nonNullInstanceIsReturned() {
        //given
        Container container = new Container();
        container.register(Foo.class);

        //when
        Object resolve = container.resolve(Foo.class);

        //then
        assertThat(resolve).isNotNull()
                .isInstanceOf(Foo.class);
    }

    @Test
    void resolve_transitiveClassesRegistered_nonNullInstanceIsReturned() {
        //given
        Container container = new Container();
        Class<A> clazz = A.class;
        container.register(clazz);
        container.register(B.class);
        container.register(C.class);

        //when
        Object resolve = container.resolve(clazz);

        //then
        assertThat(resolve).isNotNull()
                .isInstanceOf(clazz);
    }

    @Test
    void resolve_twiceResolvingRegisteredClass_singletonInstanceIsReturned() {
        //given
        Container container = new Container();
        Class<Foo> clazz = Foo.class;
        container.register(clazz);

        //when
        Object first = container.resolve(clazz);
        Object second = container.resolve(clazz);

        //then
        assertThat(first).isSameAs(second);
    }

    @Test
    void resolve_circularDependencies_breaksWithIllegalStateException() {
        //given
        Container container = new Container();
        Class<CircA> circAClass = CircA.class;
        container.register(circAClass);
        Class<CircB> circBClass = CircB.class;
        container.register(circBClass);

        //then
        assertThatThrownBy(() -> container.resolve(circAClass))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Class: " + circBClass + " has circular dependency: " + circAClass + " -> " + circBClass + " -> " + circAClass);
    }
}