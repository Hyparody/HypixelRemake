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

    constructor(private socketService: SocketService) {
        this.optionsObservable = this.myControl.valueChanges.pipe(
            startWith(''),
            switchMap(value => from(this.searchPlayer(value)))
        );
    }

    async searchPlayer(query: string) {
        this.socketService.emit('searchPlayer', query, (response: any) => {
            //this.options = response;
        });
        return [{
            _id: "a4f368c7-c83c-4f5d-b199-4f7385b066c1",
            playername: "UltraDev",
        }, {
            _id: "59206113-120e-41b6-8128-d724cbc9a898",
            playername: "_covy"
        }]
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
    }
}
