import {Component, OnInit} from '@angular/core';
import {SocketService} from "../socket.service";

@Component({
  selector: 'app-user-lookup',
  templateUrl: './user-lookup.component.html',
  styleUrls: ['./user-lookup.component.css']
})
export class UserLookupComponent implements OnInit {
  uuid: string | undefined;

  error: string | undefined;

  constructor(private socketService: SocketService) {
  }

  ngOnInit(): void {
  }

  search(value: string) {
    this.socketService.once("lookup_" + value, (res) => {
      if (res.uuid) {
        this.uuid = res.uuid;
      } else {
        this.error = "Could not find that user!";
      }
    });
    this.socketService.emit("playerLookup", value);
    // TODO: Should we use the Mojang API to have real autocompletions and UUID instead of converting through the server?

    this.uuid = "a4f368c7-c83c-4f5d-b199-4f7385b066c1";
    console.log(value)
  }
}
