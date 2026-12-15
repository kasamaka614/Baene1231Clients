package com.baene1231.client;

import net.fabricmc.api.ClientModInitializer;

public class BaeneClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.out.println("Baene1231Clients loaded!");
    }
}
