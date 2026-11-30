import { Client } from "@stomp/stompjs";
import WebSocket from "ws";

const accessToken = process.env.ACCESS_TOKEN;

if (!accessToken) {
    throw new Error(
        "ACCESS_TOKEN environment variable is required."
    );
}

const client = new Client({

    webSocketFactory: () => {
        return new WebSocket(
            "ws://localhost:8080/ws/notifications",
            {
                headers: {
                    Cookie: `ACCESS_TOKEN=${accessToken}`
                }
            }
        );
    },

    reconnectDelay: 0,

    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,

    onConnect: () => {

        console.log("STOMP CONNECTED.");

        client.subscribe(
            "/user/queue/notifications",
            message => {
                console.log("\nNEW NOTIFICATION:");

                try {
                    console.log(JSON.parse(message.body));
                } catch {
                    console.log(message.body);
                }
            }
        );

        client.subscribe(
            "/user/queue/notifications/unread-count",
            message => {
                console.log(
                    "\nUNREAD COUNT:",
                    message.body
                );
            }
        );

        console.log("Notification subscriptions established.");

        // Fetch initial unread count after subscriptions are active.
        fetch(
            "http://localhost:8080/api/v1/notifications/unread/count",
            {
                headers: {
                    Authorization: `Bearer ${accessToken}`
                }
            }
        )
            .then(async response => {
                const body = await response.json();

                if (!response.ok) {
                    throw new Error(JSON.stringify(body));
                }

                console.log("\nINITIAL UNREAD COUNT:");
                console.log(body);
            })
            .catch(error => {
                console.error(
                    "Unread count request failed:",
                    error.message
                );
            });
    },

    onStompError: frame => {
        console.error("\nSTOMP ERROR:");
        console.error(frame.headers);
        console.error(frame.body);
    },

    onWebSocketError: error => {
        console.error("\nWEBSOCKET ERROR:");
        console.error(error);
    },

    onWebSocketClose: event => {
        console.log(
            "\nWEBSOCKET CLOSED:",
            event.code,
            event.reason
        );
    }
});

client.activate();

process.on("SIGINT", async () => {
    console.log("\nClosing STOMP connection...");
    await client.deactivate();
    process.exit(0);
});
