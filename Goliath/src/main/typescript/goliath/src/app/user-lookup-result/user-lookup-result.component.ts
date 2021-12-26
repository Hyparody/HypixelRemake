import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {SocketService} from "../socket.service";
import {JsonEditorOptions} from "ang-jsoneditor";

@Component({
  selector: 'app-user-lookup-result',
  templateUrl: './user-lookup-result.component.html',
  styleUrls: ['./user-lookup-result.component.css']
})
export class UserLookupResultComponent implements OnInit, OnDestroy {
  @Input()
  uuid: string = '';
  data: any = undefined;

  public editorOptions: JsonEditorOptions;

  constructor(private socketService: SocketService) {
    this.editorOptions = new JsonEditorOptions();
    this.editorOptions.name = this.uuid;
  }

  ngOnInit(): void {
    this.socketService.socket.on("playerdata-" + this.uuid, data => {
      this.data = data
    });

    this.data = {uuid:"123", headUrl:"123.png"}

    this.socketService.socket.send("trackPlayerData", this.uuid);
  }

  ngOnDestroy() {
    this.socketService.socket.off("playerdata-" + this.uuid);
    this.socketService.socket.send("untrackPlayerData", this.uuid);
  }

  jsonChange(event: any) {
    console.log(event);
  }
}
