package com.babaluga.dtiplus;

import com.babaluga.dtiplus.cli.Cli;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.exit(new Cli().run(args));
    }
}
