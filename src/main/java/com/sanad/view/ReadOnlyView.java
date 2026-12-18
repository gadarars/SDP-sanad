package com.sanad.view;

/**
 * VIEW: a screen that only lists rows, so it has no form and no Add, Update or Delete.
 */
public abstract class ReadOnlyView<T> extends CrudView<T> {

    protected ReadOnlyView(String title, String noun) {
        super(title, noun);
    }

    @Override
    protected void fill(T item) {
    }

    @Override
    protected void clearForm() {
    }

    @Override
    protected void add() {
    }

    @Override
    protected void update(T item) {
    }

    @Override
    protected void delete(T item) {
    }

    @Override
    protected String describe(T item) {
        return "";
    }
}
