import {Injectable} from '@angular/core';
import {io, Socket} from 'socket.io-client'
import {ReservedOrUserEventNames, ReservedOrUserListener} from "@socket.io/component-emitter";

interface WaitingEmit {
  name: string;
  args: any[]
}

@Injectable({
  providedIn: "any"
})
export class SocketService {
  private socket: Socket;
  private waiting: WaitingEmit[] = [];

  private authenticated: boolean = false;

  constructor() {
    console.log("Creating websocket!");
    this.socket = io();

    this.socket.on("connect", () => {
      console.log("WebSocket connected!");
    });
    this.socket.once("requestAuth", () => {
      let token = (<any>window).goliath_session as string;
      console.log("Authenticating as " + token);
      this.socket.emit("goliathAuth", token);
    });
    this.socket.on("authenticated", () => { // TODO: Handle incoming data
      console.log("Authenticated!");
      this.authenticated = true;
      this.waiting.forEach(w => this.emit(w.name, ...w.args));
    })
  }

  on(name: string, listener: (...args: any[]) => void): this {
    this.socket.on(name, listener);
    return this;
  }
  off(name: string): this {
    this.socket.off(name);
    return this;
  }
  once(name: string, listener: (...args: any[]) => void): this {
    this.socket.once(name, listener);
    return this;
  }

  emit(name: string, ...args: (any | ((...params: any[]) => void))[]): void {
    if (this.authenticated) {
      this.socket.emit(name, ...args);
    } else {
      this.waiting.push({name: name, args: args});
    }
  }
}
