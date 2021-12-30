import {Component, OnInit} from '@angular/core';
import {SocketService} from "../socket.service";
import {FormControl} from '@angular/forms';
import {from, Observable, switchMap} from 'rxjs';
import {startWith} from 'rxjs/operators';

interface PlayerEntry {
  _id: string;
  playername: string;
}

@Component({
  selector: 'app-user-lookup',
  templateUrl: './user-lookup.component.html',
  styleUrls: ['./user-lookup.component.css']
})
export class UserLookupComponent implements OnInit {
  uuid: string | undefined;
  error: string | undefined;
  myControl = new FormControl();
  optionsObservable: Observable<PlayerEntry[] | undefined>;

  options: PlayerEntry[] | undefined;

  constructor(private socketService: SocketService) {
    this.optionsObservable = this.myControl.valueChanges.pipe(
      startWith(''),
      switchMap(value => from(this.searchPlayer(value)))
    );
  }

  async searchPlayer(query: string): Promise<PlayerEntry[]> {
    return new Promise(resolve => {
      this.socketService.emit('searchPlayer', query, (response: any) => {
        this.options = response;
        resolve(response);
      });
    });
  }

  ngOnInit(): void {
  }

  search(value: string) {
    if (!this.options) return;
    this.uuid = this.options!.filter(opt => opt.playername.toLowerCase() === value.toLowerCase())[0]._id;
  }
}
