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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 1466, 0, 0.0, 26.86357435197817, 2, 103, 24.0, 51.0, 59.0, 77.0, 4.8909380859283775, 30.42105013899639, 1.3028598361318886], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["POST - Login", 10, 0, 0.0, 70.2, 59, 97, 66.5, 95.80000000000001, 97.0, 97.0, 1.1109876680368849, 1.017139588656816, 0.2463918939562271], "isController": false}, {"data": ["GET - Mine Transactions", 162, 0, 0.0, 14.018518518518514, 3, 84, 11.0, 28.0, 34.54999999999998, 76.44000000000005, 0.5586014275369815, 3.8502780615323613, 0.12482058808316955], "isController": false}, {"data": ["GET - Mine Filtered by Date", 160, 0, 0.0, 10.200000000000001, 2, 41, 7.0, 20.0, 27.94999999999999, 39.77999999999997, 0.5618490452077788, 3.8099393894368867, 0.1727246869447351], "isController": false}, {"data": ["GET - Friends Transactions", 160, 0, 0.0, 27.675000000000004, 13, 84, 25.5, 41.900000000000006, 51.94999999999999, 83.38999999999999, 0.5602005517975435, 3.9057747321978766, 0.1300934484545467], "isController": false}, {"data": ["GET - Friends Filtered by Date", 158, 0, 0.0, 21.765822784810126, 4, 103, 18.0, 36.099999999999994, 50.04999999999998, 77.62999999999985, 0.5550266799217342, 3.777047259160575, 0.1755041345974827], "isController": false}, {"data": ["GET - Everyone Filtered by Amount", 164, 0, 0.0, 41.810975609756085, 18, 77, 41.0, 59.0, 67.75, 77.0, 0.5606971790777899, 2.864451563798108, 0.146354330488251], "isController": false}, {"data": ["GET - Everyone Transactions", 167, 0, 0.0, 46.52694610778446, 27, 98, 46.0, 62.0, 73.0, 95.95999999999998, 0.5606190308340467, 2.8893608796179735, 0.12910353932725716], "isController": false}, {"data": ["GET - Everyone Filtered by Date", 164, 0, 0.0, 38.987804878048806, 17, 75, 38.0, 55.5, 60.75, 75.0, 0.55851652561854, 2.7484130755444687, 0.17552084220205358], "isController": false}, {"data": ["GET - Mine Filtered by Amount", 162, 0, 0.0, 11.685185185185189, 3, 56, 9.0, 22.700000000000017, 33.0, 48.440000000000055, 0.5580626270281442, 3.815130182317682, 0.14185706534844464], "isController": false}, {"data": ["GET - Friends Filtered by Amount", 159, 0, 0.0, 25.13207547169811, 7, 95, 21.0, 42.0, 51.0, 85.40000000000009, 0.5563603535512587, 3.8623059518310905, 0.14630019271412875], "isController": false}]}, function(index, item){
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
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 1466, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
