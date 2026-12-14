const prependBaseClass = (icons, baseClass) => {
  return Object.entries(icons).map((iconentry) => {
    let mod = iconentry;
    mod[1] = baseClass + " " + mod[1];
    return mod;
  });
};

const iconsSakai = {
  all: "si-th-large",
  bell: "si-bell",
  calendar: "si-calendar",
  chevronDown: "si-chevron-down",
  chevronUp: "si-chevron-up",
  delete: "si-trash",
  edit: "si-edit",
  error: "si-ban",
  fileImage: "si-file-image",
  fileVideo: "si-file-earmark-video",
  hourglassEmty: "si-hourglass",
  link: "si-link",
  maximize: "si-arrows-alt",
  menuKebab: "si-three-dots-vertical",
  permissions: "si-locked",
  plus: "si-add",
  question: "si-question",
  search: "si-search",
  template: "si-book",
  videocamera: "si-video-camera",
  attachment: "si-attachment",
  chat: "si-chat-dots",
  close: "si-close",
  live: "si-empty-circle",
  play: "si-play",
  presentation: "si-desktop",
  remove: "si-trash",
  refresh: "si-refresh",
  spinner: "si-spinner si-spin",
  download: "si-download",
  fileCsv: "si-file-earmark",
  eye: "si-visible"
};
const iconsBootstrap = {
};

const _si = prependBaseClass(iconsSakai, "si");
const _bi = prependBaseClass(iconsBootstrap, "bi");

export const si = Object.fromEntries(_si);
export const bi = Object.fromEntries(_bi);

export default { ...si, ...bi };
