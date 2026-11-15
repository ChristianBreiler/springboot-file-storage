// Maps the backend Color enum to Tailwind text color classes for the folder icon.
// Returns an empty string for null/unknown colors so the default styling is kept.
const FOLDER_COLOR_CLASSES = {
    RED: "text-red-500",
    BLUE: "text-blue-500",
    GREEN: "text-green-500",
    YELLOW: "text-yellow-500",
    ORANGE: "text-orange-500",
};

export const getFolderColorClass = (color) => FOLDER_COLOR_CLASSES[color] ?? "";
