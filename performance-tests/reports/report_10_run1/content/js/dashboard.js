/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 100.0, "KoPercent": 0.0};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [1.0, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "POST - Login"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Mine Transactions"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Mine Filtered by Date"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Friends Transactions"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Friends Filtered by Date"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Everyone Filtered by Amount"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Everyone Transactions"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Everyone Filtered by Date"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Mine Filtered by Amount"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Friends Filtered by Amount"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 1481, 0, 0.0, 27.315327481431442, 2, 163, 23.0, 52.0, 60.899999999999864, 82.0, 4.953276654381025, 30.832614037614466, 1.3183825647421017], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["POST - Login", 10, 0, 0.0, 79.0, 60, 163, 69.0, 155.00000000000003, 163.0, 163.0, 1.1205737337516808, 1.0256970318803227, 0.24851786614746751], "isController": false}, {"data": ["GET - Mine Transactions", 165, 0, 0.0, 12.896969696969697, 3, 56, 12.0, 21.0, 27.0, 50.72000000000003, 0.5658610862475179, 3.901112506473108, 0.12632741579815562], "isController": false}, {"data": ["GET - Mine Filtered by Date", 161, 0, 0.0, 10.56521739130434, 2, 62, 8.0, 20.0, 24.900000000000006, 56.41999999999996, 0.5628701483040478, 3.823453489139403, 0.17292661230832698], "isController": false}, {"data": ["GET - Friends Transactions", 161, 0, 0.0, 28.534161490683214, 13, 69, 26.0, 44.60000000000002, 50.80000000000001, 67.13999999999999, 0.5624984714715449, 3.9216683484119024, 0.13051517632230814], "isController": false}, {"data": ["GET - Friends Filtered by Date", 159, 0, 0.0, 20.358490566037737, 5, 57, 18.0, 34.0, 43.0, 57.0, 0.5630451179738875, 3.8323904430173554, 0.17793312976065273], "isController": false}, {"data": ["GET - Everyone Filtered by Amount", 167, 0, 0.0, 44.03592814371259, 19, 131, 43.0, 62.0, 69.79999999999998, 100.3999999999997, 0.5691771811074076, 2.901266584314908, 0.14840517491121516], "isController": false}, {"data": ["GET - Everyone Transactions", 168, 0, 0.0, 47.0595238095238, 26, 103, 46.0, 67.1, 72.0, 95.41000000000003, 0.5666620569158068, 2.9271742283445707, 0.13038708415268843], "isController": false}, {"data": ["GET - Everyone Filtered by Date", 167, 0, 0.0, 42.10179640718562, 20, 133, 39.0, 60.20000000000002, 70.19999999999999, 101.03999999999968, 0.5700495294531279, 2.8256166593988197, 0.17903718058452264], "isController": false}, {"data": ["GET - Mine Filtered by Amount", 163, 0, 0.0, 11.0, 2, 61, 9.0, 21.599999999999994, 29.39999999999995, 50.75999999999976, 0.5630105521302868, 3.8544223475035837, 0.14295527109994302], "isController": false}, {"data": ["GET - Friends Filtered by Amount", 160, 0, 0.0, 24.49999999999999, 9, 101, 21.0, 42.60000000000002, 51.94999999999999, 89.40999999999974, 0.5623170273110352, 3.904448141849742, 0.14771804721354342], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": []}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 1481, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
