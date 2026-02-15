import Sigma from 'sigma';
import Graph from 'graphology';
import { EdgeArrowProgram } from "sigma/rendering";
import forceAtlas2 from 'graphology-layout-forceatlas2';

let renderer: Sigma | null = null;

async function loadGraph() {
    const container = document.getElementById('sigma-container')!;

    const path = (document.getElementById('filePath') as HTMLInputElement).value;
    const iter = (document.getElementById('iterations') as HTMLInputElement).value;
    const decay = (document.getElementById('decay') as HTMLInputElement).value;
    const topK = (document.getElementById('topK') as HTMLInputElement).value;
    const threshold = (document.getElementById('threshold') as HTMLInputElement).value;
    const norm = (document.getElementById('norm') as HTMLInputElement).value;
    const fraudMode = (document.getElementById('fraudMode') as HTMLSelectElement).value;
    const manualFrauds = (document.getElementById('fraudIds') as HTMLInputElement).value;

    if (!path) {
        alert("لطفاً مسیر فایل را وارد کنید.");
        return;
    }

    if (renderer) {
        renderer.kill();
        container.innerHTML = "";
    }

    try {
        let url = `http://localhost:8080/api/graph?path=${encodeURIComponent(path)}` +
            `&iterations=${iter}&decay=${decay}&topK=${topK}&threshold=${threshold}&norm=${norm}`;

        if (fraudMode === 'manual' && manualFrauds) {
            url += `&manualFrauds=${encodeURIComponent(manualFrauds)}`;
        }

        const response = await fetch(url);
        if (!response.ok) throw new Error("خطا در پاسخ سرور");

        const data = await response.json();
        const graph = new Graph();

        data.nodes.forEach((node: any) => {
            graph.addNode(node.key, {
                label: node.attributes.label,
                x: node.attributes.x,
                y: node.attributes.y,
                size: node.attributes.size,
                color: node.attributes.color
            });
        });

        // ۵. افزودن یال‌ها
        data.edges.forEach((edge: any) => {
            if (!graph.hasEdge(edge.source, edge.target)) {
                graph.addEdge(edge.source, edge.target, { color: "#ccc", size: 0.3, type: "arrow"});
            }
        });

        forceAtlas2.assign(graph, {
            iterations: 200,
            settings: {
                gravity: 0,
                scalingRatio: 800,
                linLogMode: true,
                adjustSizes: true,
                barnesHutOptimize: true,
                barnesHutTheta: 0.5
            }
        });


        renderer = new Sigma(graph, container, {
            defaultEdgeType: "arrow", // پیکانی کردن یال‌ها
                edgeProgramClasses: {
                arrow: EdgeArrowProgram,
            },
            renderEdgeLabels: false
        });

        renderer.refresh();
        renderer.getCamera().animatedReset();

    } catch (e) {
        console.error(e);
        alert("خطا در اتصال به بک‌اِند! مطمئن شوید پارامترها درست هستند.");
    }
}

// گوش دادن به کلیک دکمه اصلی
document.getElementById('loadBtn')?.addEventListener('click', loadGraph);