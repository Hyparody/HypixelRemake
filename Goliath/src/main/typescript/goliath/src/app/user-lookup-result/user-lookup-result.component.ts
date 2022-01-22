import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {SocketService} from "../socket.service";
import {JsonEditorOptions, JsonEditorTreeNode} from "ang-jsoneditor";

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
    this.editorOptions.name = 'playerdata';

    // Disable editting _id and playername
    this.editorOptions.onEditable = (node: JsonEditorTreeNode | {}) => {
      let node2 = node as JsonEditorTreeNode;
      return !((node2.field === "_id" || node2.field === "playername") && node2.path.length == 1);
    }
    this.editorOptions.enableTransform = true;


    (<any> window).testEditor = this;
  }

  ngOnInit(): void {
    this.socketService.on("playerdata-" + this.uuid, data => this.data = data);

    this.socketService.emit("trackPlayerData", this.uuid);
  }

  ngOnDestroy() {
    this.socketService.off("playerdata-" + this.uuid);
    this.socketService.emit("untrackPlayerData", this.uuid);
  }

  jsonChange(event: any) {
    console.log(event);
  }
}
