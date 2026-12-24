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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.8609529156974413, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.6, 500, 1500, "POST - Login"], "isController": false}, {"data": [0.8690476190476191, 500, 1500, "GET - Mine Transactions"], "isController": false}, {"data": [0.9288856304985337, 500, 1500, "GET - Mine Filtered by Date"], "isController": false}, {"data": [0.9154929577464789, 500, 1500, "GET - Friends Transactions"], "isController": false}, {"data": [0.8589164785553047, 500, 1500, "GET - Friends Filtered by Date"], "isController": false}, {"data": [0.7818052594171997, 500, 1500, "GET - Everyone Filtered by Amount"], "isController": false}, {"data": [0.7956152758132956, 500, 1500, "GET - Everyone Transactions"], "isController": false}, {"data": [0.8117394416607016, 500, 1500, "GET - Everyone Filtered by Date"], "isController": false}, {"data": [0.9163649529326575, 500, 1500, "GET - Mine Filtered by Amount"], "isController": false}, {"data": [0.8962686567164179, 500, 1500, "GET - Friends Filtered by Amount"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 12467, 0, 0.0, 363.370818962058, 2, 3153, 202.0, 894.0, 1337.5999999999985, 2036.3199999999997, 41.56206973573231, 255.2834374979164, 11.074877234040425], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["POST - Login", 100, 0, 0.0, 913.7199999999999, 59, 2822, 481.5, 2326.8, 2525.95, 2821.0499999999997, 8.346548702111676, 7.647606757574493, 1.852787095192388], "isController": false}, {"data": ["GET - Mine Transactions", 1386, 0, 0.0, 340.9848484848485, 3, 2587, 182.5, 896.8999999999994, 1302.6499999999999, 1955.7799999999993, 4.761021455512274, 32.8048368186518, 1.0646535270546935], "isController": false}, {"data": ["GET - Mine Filtered by Date", 1364, 0, 0.0, 227.53519061583586, 2, 2483, 106.0, 593.5, 860.0, 1636.7999999999993, 4.7911763672766865, 32.55170028693491, 1.4737795935930311], "isController": false}, {"data": ["GET - Friends Transactions", 1349, 0, 0.0, 255.6767976278725, 13, 2266, 130.0, 636.0, 941.5, 1674.0, 4.776286393071729, 33.291820111653216, 1.1100200830185138], "isController": false}, {"data": ["GET - Friends Filtered by Date", 1329, 0, 0.0, 360.1068472535741, 5, 2426, 230.0, 843.0, 1159.5, 1933.0000000000023, 4.75226707097291, 32.38901445548281, 1.5036016067507938], "isController": false}, {"data": ["GET - Everyone Filtered by Amount", 1407, 0, 0.0, 516.908315565033, 22, 3145, 353.0, 1247.2000000000003, 1671.3999999999996, 2298.040000000001, 4.745426582483406, 23.169832629487413, 1.2392465349448223], "isController": false}, {"data": ["GET - Everyone Transactions", 1414, 0, 0.0, 499.9830268741158, 26, 2949, 330.0, 1214.0, 1655.25, 2388.5499999999925, 4.739654213063211, 23.40740448415199, 1.0922439803207145], "isController": false}, {"data": ["GET - Everyone Filtered by Date", 1397, 0, 0.0, 463.62347888332187, 19, 3153, 292.0, 1148.0, 1507.4999999999995, 2203.3999999999996, 4.748777113409771, 22.405048757185202, 1.4932113700833842], "isController": false}, {"data": ["GET - Mine Filtered by Amount", 1381, 0, 0.0, 255.2411296162204, 2, 2215, 122.0, 668.8, 978.8999999999985, 1763.2600000000004, 4.813138019608049, 32.95250653049773, 1.2240769137102985], "isController": false}, {"data": ["GET - Friends Filtered by Amount", 1340, 0, 0.0, 296.9276119402988, 7, 2168, 175.0, 698.0, 974.9000000000001, 1635.6999999999975, 4.767275146486981, 33.110417174375534, 1.2542551655116103], "isController": false}]}, function(index, item){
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
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 12467, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
