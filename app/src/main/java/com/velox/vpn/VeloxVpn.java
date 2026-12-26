
package com.velox.vpn;

import android.content.Context;

import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class VeloxVpn {

    private final GoBackend backend;

    private final Tunnel tunnel;

    public VeloxVpn(Context context) {

        backend = new GoBackend(
                context.getApplicationContext()
        );

        tunnel = new Tunnel() {

            @Override
            public String getName() {
                return "Velox";
            }

            @Override
            public void onStateChange(State state) {
            }
        };
    }

    public void connect(String configText)
            throws Exception {

        Config config = Config.parse(
                new ByteArrayInputStream(
                        configText.getBytes(
                                StandardCharsets.UTF_8
                        )
                )
        );

        backend.setState(
                tunnel,
                Tunnel.State.UP,
                config
        );
    }

    public void disconnect() throws Exception {

        backend.setState(
                tunnel,
                Tunnel.State.DOWN,
                null
        );
    }

    public Tunnel.State getState() {

        return backend.getState(tunnel);
    }
}
