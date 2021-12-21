import { Component, OnInit } from '@angular/core';
import {Chart} from "chart.js";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  constructor() { }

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
