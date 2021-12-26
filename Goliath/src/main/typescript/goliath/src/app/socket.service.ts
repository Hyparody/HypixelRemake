import { Injectable } from '@angular/core';
import { Socket, io } from 'socket.io-client'

@Injectable({
  providedIn: "any"
})
export class SocketService {
  socket: Socket;

  constructor() {
    console.log("Starting socket service");
    this.socket = io();

    this.socket.on("connect", () => {
      console.log("This is a test!");
      console.log("We found a token: " + (<any> window).goliath_session);
    })
  }
}
