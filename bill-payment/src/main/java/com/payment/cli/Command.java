package com.payment.cli;

import java.util.List;

/**
 * Command
 */
@FunctionalInterface
public interface Command {

    String execute(List<String> args);
}