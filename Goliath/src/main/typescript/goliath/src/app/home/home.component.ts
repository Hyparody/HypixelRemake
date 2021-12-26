import {Component, OnInit, ViewChild} from '@angular/core';
import {Chart} from "chart.js";
import {JsonEditorComponent, JsonEditorOptions} from "ang-jsoneditor";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  public editorOptions: JsonEditorOptions;
  public data: any;
  // @ViewChild(JsonEditorComponent, { static: false }) editor: JsonEditorComponent;

  constructor() {
    this.editorOptions = new JsonEditorOptions()
    this.editorOptions.modes = ['code', 'text', 'tree', 'view']; // set all allowed modes
    //this.options.mode = 'code'; //set only one mode

    this.data = {"products":[{"name":"car","product":[{"name":"honda","model":[{"id":"civic","name":"civic"},{"id":"accord","name":"accord"},{"id":"crv","name":"crv"},{"id":"pilot","name":"pilot"},{"id":"odyssey","name":"odyssey"}]}]}]}
  }

  ngOnInit(): void {

    let ctx = document.getElementById("testChart");
    const data = {
      labels: ["a", "b", "c", "d", "e", "f"],
      datasets: [
        {
          label: 'Test',
          data: [25, 20, 23, 24, 32, 50],
          fill: false,
          tension: 0.4,
          pointRadius: 0
        }
      ]
    }
    let myChart = new Chart(ctx as HTMLCanvasElement, {
      type: "line",
      data: data,
      options: {
        responsive: true
      }
    });
    myChart.update();

  }

}
