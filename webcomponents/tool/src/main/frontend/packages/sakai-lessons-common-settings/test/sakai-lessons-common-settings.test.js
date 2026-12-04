import "../sakai-lessons-common-settings.js";
import { expect, fixture, html, waitUntil } from "@open-wc/testing";
import fetchMock from "fetch-mock";
import { mockTranslations } from "../../../test/component-i18n.js";

describe("sakai-lessons-common-settings", () => {

  beforeEach(() => {
    fetchMock.mockGlobal();
    mockTranslations(fetchMock);
  });

  afterEach(() => fetchMock.hardReset());

  it("renders prerequisite and required, and emits settings-changed", async () => {

    const el = await fixture(html`
      <sakai-lessons-common-settings show-required></sakai-lessons-common-settings>
    `);
    await waitUntil(() => el.querySelector("input"));

    const inputs = el.querySelectorAll("input[type='checkbox']");
    expect(inputs.length).to.equal(2);

    let detail;
    el.addEventListener("settings-changed", e => { detail = e.detail; });
    inputs[0].checked = true;
    inputs[0].dispatchEvent(new Event("change"));
    expect(detail.prerequisite).to.be.true;

    inputs[1].checked = true;
    inputs[1].dispatchEvent(new Event("change"));
    expect(detail.required).to.be.true;
    expect(el.getSettings()).to.deep.equal({
      prerequisite: true,
      required: true,
      selectedGroups: [],
    });
  });

  it("emits selected groups without touching external form fields", async () => {

    const el = await fixture(html`
      <sakai-lessons-common-settings
          show-groups
          groups-expanded
          .groups=${[ { id: "g1", name: "Alpha" }, { id: "g2", name: "Beta" } ]}>
      </sakai-lessons-common-settings>
    `);
    await waitUntil(() => el.querySelector("input[value='g1']"));

    let detail;
    el.addEventListener("settings-changed", e => { detail = e.detail; });
    const groupInput = el.querySelector("input[value='g1']");
    groupInput.checked = true;
    groupInput.dispatchEvent(new Event("change"));

    expect(detail.selectedGroups).to.deep.equal([ "g1" ]);
    expect(el.getSettings().selectedGroups).to.deep.equal([ "g1" ]);
  });

  it("toggles groups with details/summary", async () => {

    const el = await fixture(html`
      <sakai-lessons-common-settings
          show-groups
          .groups=${[ { id: "g1", name: "Alpha" } ]}>
      </sakai-lessons-common-settings>
    `);
    await waitUntil(() => el.querySelector("details"));
    const details = el.querySelector("details");
    expect(details.open).to.be.false;
    expect(el.querySelector("input[value='g1']")).to.exist;
    details.open = true;
    details.dispatchEvent(new Event("toggle"));
    await el.updateComplete;
    expect(el.groupsExpanded).to.be.true;
    expect(el.querySelector("summary").textContent).to.include("Edit the groups");
  });

  it("hides required when show-required is absent", async () => {

    const el = await fixture(html`
      <sakai-lessons-common-settings></sakai-lessons-common-settings>
    `);
    await waitUntil(() => el.querySelector("input"));
    expect(el.querySelectorAll("input[type='checkbox']").length).to.equal(1);
  });
});
