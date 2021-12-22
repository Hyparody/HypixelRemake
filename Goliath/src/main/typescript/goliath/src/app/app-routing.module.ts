import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import {HomeComponent} from "./home/home.component";
import {UserLookupComponent} from "./user-lookup/user-lookup.component";

const routes: Routes = [
  { path: "", component: HomeComponent },
  { path: "userlookup", component: UserLookupComponent }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
