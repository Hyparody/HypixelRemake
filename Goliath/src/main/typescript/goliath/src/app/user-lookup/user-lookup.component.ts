import { Component, OnInit } from '@angular/core';
import {SocketService} from "../socket.service";

@Component({
  selector: 'app-user-lookup',
  templateUrl: './user-lookup.component.html',
  styleUrls: ['./user-lookup.component.css']
})
export class UserLookupComponent implements OnInit {

  uuid:string|undefined;

  constructor(private socketService: SocketService) { }

  ngOnInit(): void {
  }

  search(value:string) {
    this.uuid="123";
    console.log(value)
  }
}