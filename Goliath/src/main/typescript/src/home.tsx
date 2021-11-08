import {io} from "socket.io-client";

console.log("Creating home socket");
const homeSocket = io("/home");

homeSocket.on("testMessage", str => {
    console.log(str);
})