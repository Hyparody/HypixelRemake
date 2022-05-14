import {Injectable} from '@angular/core';
import {io, Socket} from 'socket.io-client'

interface WaitingEmit {
  name: string;
  args: any[]
}

interface UserData {
  username: string;
  profileImage: string;
}

@Injectable({
  providedIn: "any"
})
export class SocketService {
  private socket: Socket;
  private waiting: WaitingEmit[] = [];

  private account: UserData | undefined;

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
    this.socket.once("authenticated", (name, profileImage) => {
      console.log("Authenticated!");
      this.account = {
        username: name,
        profileImage: profileImage
      };
      this.waiting.forEach(w => this.emit(w.name, ...w.args));
    });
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
    if (this.account) {
      this.socket.emit(name, ...args);
    } else {
      this.waiting.push({name: name, args: args});
    }
  }
}
