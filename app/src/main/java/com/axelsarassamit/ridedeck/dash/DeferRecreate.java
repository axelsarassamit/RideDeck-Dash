package com.axelsarassamit.ridedeck.dash;

/** Activities with an active file operation defer visual recreation until it is idle. */
interface DeferRecreate {
    boolean isBusy();
}
