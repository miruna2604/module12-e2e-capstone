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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9993019684489739, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "POST - Login"], "isController": false}, {"data": [0.9993710691823899, 500, 1500, "GET - Mine Transactions"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Mine Filtered by Date"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Friends Transactions"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Friends Filtered by Date"], "isController": false}, {"data": [0.9975247524752475, 500, 1500, "GET - Everyone Filtered by Amount"], "isController": false}, {"data": [0.998766954377312, 500, 1500, "GET - Everyone Transactions"], "isController": false}, {"data": [0.99812734082397, 500, 1500, "GET - Everyone Filtered by Date"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Mine Filtered by Amount"], "isController": false}, {"data": [1.0, 500, 1500, "GET - Friends Filtered by Amount"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 7163, 0, 0.0, 52.085997487086466, 1, 635, 37.0, 107.0, 149.0, 306.3599999999997, 23.885822898777867, 146.92702515130802, 6.362119802174167], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["POST - Login", 50, 0, 0.0, 125.30000000000003, 59, 477, 76.5, 293.99999999999994, 385.6499999999994, 477.0, 4.928536224741252, 4.515482534499753, 1.09448157959586], "isController": false}, {"data": ["GET - Mine Transactions", 795, 0, 0.0, 39.77358490566038, 3, 559, 18.0, 98.0, 135.39999999999986, 298.0, 2.7180416424493146, 18.720248048010188, 0.6073524949570925], "isController": false}, {"data": ["GET - Mine Filtered by Date", 785, 0, 0.0, 30.243312101910806, 1, 409, 13.0, 75.0, 103.39999999999986, 195.53999999999985, 2.720414196056959, 18.456252528728957, 0.836321601474915], "isController": false}, {"data": ["GET - Friends Transactions", 781, 0, 0.0, 49.522407170294464, 13, 417, 33.0, 99.80000000000007, 131.5999999999999, 251.3599999999999, 2.7252425151790076, 18.99730973353863, 0.6328914210255426], "isController": false}, {"data": ["GET - Friends Filtered by Date", 767, 0, 0.0, 43.54758800521513, 3, 403, 25.0, 99.0, 135.5999999999999, 276.83999999999446, 2.701607932230852, 18.393607401683663, 0.8543343889241121], "isController": false}, {"data": ["GET - Everyone Filtered by Amount", 808, 0, 0.0, 72.8799504950496, 19, 551, 51.5, 129.10000000000002, 186.0, 414.48999999999876, 2.7292226106635593, 13.361689287041258, 0.7122897877928087], "isController": false}, {"data": ["GET - Everyone Transactions", 811, 0, 0.0, 80.52651048088786, 26, 635, 57.0, 144.80000000000007, 218.19999999999993, 358.64, 2.7185116902706783, 13.464925259783794, 0.6260769766613593], "isController": false}, {"data": ["GET - Everyone Filtered by Date", 801, 0, 0.0, 72.60299625468161, 17, 621, 51.0, 131.80000000000007, 178.89999999999998, 375.98, 2.7200673734540444, 12.857752345888317, 0.8548262996301931], "isController": false}, {"data": ["GET - Mine Filtered by Amount", 791, 0, 0.0, 31.61441213653607, 2, 249, 15.0, 81.0, 110.19999999999993, 209.24000000000012, 2.71508744229152, 18.59348384913416, 0.6900112038117632], "isController": false}, {"data": ["GET - Friends Filtered by Amount", 774, 0, 0.0, 41.385012919896646, 4, 326, 27.0, 87.0, 112.75, 215.0, 2.714398939490647, 18.839245673707502, 0.7136729133934896], "isController": false}]}, function(index, item){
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
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 7163, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
