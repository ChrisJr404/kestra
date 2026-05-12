import {describe, it, expect, vi, beforeEach} from "vitest";
import {defineComponent} from "vue";
import {mount, flushPromises} from "@vue/test-utils";
import {createRouter, createMemoryHistory} from "vue-router";
import {setActivePinia, createPinia} from "pinia";

vi.mock("vue-i18n", () => ({
    useI18n: () => ({t: (key: string) => key}),
}));

vi.mock("vue-virtual-scroller", () => ({
    DynamicScroller: defineComponent({name: "DynamicScroller", template: "<div><slot/></div>"}),
    DynamicScrollerItem: defineComponent({name: "DynamicScrollerItem", template: "<div><slot/></div>"}),
}));

// Silence the CSS import that ships with vue-virtual-scroller
vi.mock("vue-virtual-scroller/dist/vue-virtual-scroller.css", () => ({}));

// These components pull in Monaco and ECharts which need browser APIs
// (queryCommandSupported, DOMMatrix) that jsdom does not implement.
// Mock them at the module level so the entire import chain is short-circuited.
vi.mock("../../../src/components/inputs/Editor.vue", () => ({default: {name: "Editor", template: "<div/>"}}));
vi.mock("../../../src/components/logs/TaskRunDetails.vue", () => ({default: {name: "TaskRunDetails", template: "<div/>"}}));
vi.mock("../../../src/components/executions/FilePreview.vue", () => ({default: {name: "FilePreview", template: "<div/>"}}));
vi.mock("../../../src/components/executions/TaskRunLine.vue", () => ({default: {name: "TaskRunLine", template: "<div/>"}}));
vi.mock("../../../src/components/flows/TaskEdit.vue", () => ({default: {name: "TaskEdit", template: "<div/>"}}));

// @ts-expect-error — Logs.vue uses Options API without lang="ts"; types are inferred as any
import Logs from "../../../src/components/executions/Logs.vue";

const KSFilterStub = defineComponent({
    name: "KSFilter",
    emits: ["filter", "search"],
    template: "<div data-test=\"ks-filter\" />",
});

const HEAVY_STUBS = {
    TaskRunDetails: true,
    Restart: true,
    LogLevelNavigator: true,
    LogLine: true,
    Collapse: true,
    KsFormItem: true,
    KsButton: true,
    KsIconButton: true,
    KsButtonGroup: true,
    KsTooltip: true,
    KsCard: true,
    Refresh: true,
    Download: true,
    ContentCopy: true,
    UnfoldMoreHorizontal: true,
    UnfoldLessHorizontal: true,
    ViewList: true,
    ViewGrid: true,
    KSFilter: KSFilterStub,
};

describe("Logs.vue — log level filter", () => {
    let router: ReturnType<typeof createRouter>;

    beforeEach(async () => {
        setActivePinia(createPinia());
        router = createRouter({
            history: createMemoryHistory(),
            routes: [{path: "/", component: {template: "<div/>"}}],
        });
        await router.push("/");
    });

    it("updates the route query when KSFilter emits a level filter", async () => {
        const wrapper = mount(Logs, {
            global: {
                plugins: [router],
                stubs: HEAVY_STUBS,
            },
        });

        const ksFilter = wrapper.findComponent(KSFilterStub);
        expect(ksFilter.exists()).toBe(true);

        // Part 1: syncFromAppliedFilters is exposed from setup() after the fix.
        // Before the fix it was not exported, making this assertion fail.
        const syncFn = (wrapper.vm as any).syncFromAppliedFilters;
        expect(typeof syncFn).toBe("function");

        // Part 2: when the function is called (as it would be via the @filter template binding),
        // it updates the route with the selected log level.
        syncFn([{key: "level", comparator: "EQUALS", value: "WARN"}]);
        await flushPromises();

        expect(router.currentRoute.value.query["filters[level][EQUALS]"]).toBe("WARN");

        // Part 3: the template @filter handler is wired — emitting from the KSFilter stub
        // also triggers the route update.
        await ksFilter.vm.$emit("filter", [{key: "level", comparator: "EQUALS", value: "ERROR"}]);
        await flushPromises();

        expect(router.currentRoute.value.query["filters[level][EQUALS]"]).toBe("ERROR");
    });
});
